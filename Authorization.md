1. คำสั่งที่ใช้บ่อยใน Authorization
คำสั่ง	ความหมาย
permitAll()	ทุกคนเข้าได้ ไม่ต้อง Login
authenticated()	ต้องผ่าน Authentication ก่อน
denyAll()	ไม่อนุญาตให้ใครเข้าถึงเลย
hasRole("ADMIN")	ต้องมี Role เป็น ADMIN
hasAnyRole("ADMIN", "USER")	ต้องมี Role อย่างน้อยหนึ่งตัวที่กำหนด
hasAuthority("SCOPE_read")	ต้องมี Authority ตรงกับที่กำหนด
hasAnyAuthority("read", "write")	ต้องมี Authority อย่างน้อยหนึ่งตัวที่กำหนด

2. อธิบายแต่ละแบบ
1. permitAll()
.requestMatchers("/api/auth/**").permitAll()


ทุกคนเรียก API นี้ได้ แม้ไม่มี Token

ตัวอย่าง:
- Register
- Login
2. authenticated()
.requestMatchers("/api/products/**").authenticated()


ต้องมี Token ที่ผ่านการตรวจสอบแล้ว ไม่ว่าจะเป็น User หรือ Admin ก็เข้าได้

3. denyAll()
.requestMatchers("/api/admin/**").denyAll()


ปิดกั้นทุกคน ไม่ว่า Login แล้วหรือไม่ก็เข้าไม่ได้

4. hasRole()
.requestMatchers("/api/admin/**").hasRole("ADMIN")


ต้องมี Role เป็น ADMIN เท่านั้น

5. hasAuthority()
.requestMatchers("/api/products/**").hasAuthority("SCOPE_read")


ต้องมี Authority ชื่อ SCOPE_read

ข้อควรจำ: hasRole("ADMIN") จะมีการเติม ROLE_ ให้อัตโนมัติ จึงเทียบเท่ากับ hasAuthority("ROLE_ADMIN")
3. แล้ว anyRequest() คืออะไร?
anyRequest() หมายถึง Request อื่น ๆ ทั้งหมดที่ยังไม่ได้จับคู่กับกฎก่อนหน้า

ตัวอย่าง:
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/products/**").authenticated()
    .anyRequest().denyAll()
)


แปลว่า:
API	สิทธิ์
/api/auth/**	ทุกคนเข้าได้
/api/admin/**	เฉพาะ ADMIN
/api/products/**	ต้อง Login
API อื่น ๆ	ห้ามเข้าทั้งหมด

สำคัญ: Spring Security จะตรวจสอบกฎจากบนลงล่าง และใช้กฎแรกที่ Match ได้
4. จำไปสอบแบบสั้น ๆ
- permitAll() = เปิดให้ทุกคน
- authenticated() = ต้อง Login
- denyAll() = ปิดทุกคน
- hasRole() = ตรวจ Role
- hasAuthority() = ตรวจ Authority
- hasAnyRole() = ตรวจว่ามี Role อย่างน้อยหนึ่งตัว
- hasAnyAuthority() = ตรวจว่ามี Authority อย่างน้อยหนึ่งตัว
- anyRequest() = Request อื่น ๆ ที่เหลือ
ทริค: ถ้าโจทย์บอกว่า API นี้ทุกคนใช้ได้ → permitAll() แต่ถ้าบอกว่า API ที่ไม่ได้ระบุไว้ห้ามเข้าทั้งหมด → anyRequest().denyAll()