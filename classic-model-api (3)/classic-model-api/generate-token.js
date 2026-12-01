const fs = require("fs");
const jwt = require("jsonwebtoken");

const privateKey = fs.readFileSync("private.pem");

const token = jwt.sign(
    {
        sub: "test-user"
    },
    privateKey,
    {
        algorithm: "RS256",
        expiresIn: "1h"
    }
);

console.log("JWT Token:");
console.log(token);