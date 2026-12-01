package sit.int261.classicmodelapi.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class ProductImageController {

    private final Path imageRoot;

    public ProductImageController(@Value("${app.images.dir:model-images}") String imagesDir) {
        this.imageRoot = Paths.get(imagesDir).toAbsolutePath().normalize();
    }

    // ดึงรูปตามหมวดหมู่และรหัสสินค้า: GET /api/product-lines/{productLine}/images/{productCode}
    @GetMapping("/product-lines/{productLine}/images/{productCode}")
    public ResponseEntity<Resource> getImageByLineAndCode(
            @PathVariable String productLine,
            @PathVariable String productCode
    ) throws IOException {
        Path target = imageRoot.resolve(productLine).resolve(productCode + ".jpg").normalize();
        if (!target.startsWith(imageRoot) || !Files.exists(target)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }
        return toImageResponse(target);
    }

    // ดึงรูปตาม productCode (ค้นหาในโฟลเดอร์ย่อยของ model-images): GET /api/products/{productCode}/image
    @GetMapping("/products/{productCode}/image")
    public ResponseEntity<Resource> getImageByProductCode(@PathVariable String productCode) throws IOException {
        if (!Files.exists(imageRoot)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Images directory not found");
        }
        String fileName = productCode + ".jpg";
        try (Stream<Path> walk = Files.walk(imageRoot, 2)) {
            Path found = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().startsWith("._"))
                    .filter(p -> !p.getFileName().toString().contains(" - Copy"))
                    .filter(p -> p.getFileName().toString().equalsIgnoreCase(fileName))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found for " + productCode));
            return toImageResponse(found);
        }
    }

    // รายชื่อหมวดหมู่จากโฟลเดอร์รูป: GET /api/image-categories
    @GetMapping("/image-categories")
    public ResponseEntity<List<String>> getCategories() throws IOException {
        if (!Files.exists(imageRoot)) {
            return ResponseEntity.ok(List.of());
        }
        try (Stream<Path> dirs = Files.list(imageRoot)) {
            List<String> categories = dirs
                    .filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> !name.startsWith(".") && !name.equals("__MACOSX"))
                    .sorted()
                    .toList();
            return ResponseEntity.ok(categories);
        }
    }

    private ResponseEntity<Resource> toImageResponse(Path filePath) throws IOException {
        Resource resource = new UrlResource(filePath.toUri());
        String contentType = Files.probeContentType(filePath);
        MediaType mediaType = (contentType != null) ? MediaType.parseMediaType(contentType) : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }
}
