using System.Security.Cryptography;

byte[] encrypted = rsa.Encrypt(data, RSAEncryptionPadding.OaepSHA256);
