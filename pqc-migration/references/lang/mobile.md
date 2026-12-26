# Mobile / React Native PQC Reference (React Native, Expo, iOS, Android)

- **APIs / files to grep:**
  - *React Native / Expo (JS/TS):* `react-native-quick-crypto`, `react-native-rsa-native`, `react-native-ssl-pinning`, `react-native-keychain`, `expo-crypto`, `expo-secure-store`, `package.json`.
  - *iOS (Swift / Obj-C / CocoaPods):* `URLSession`, `Network.framework`, `CryptoKit` (`P256`, `Curve25519`, `MLKEM768`, `MLDSA65`, `XWingMLKEM768X25519`), `SecureEnclave`, `SecKeyCreateRandomKey`, `SecKeyCreateEncryptedData`, `TrustKit`, `Podfile`, `Package.swift`.
  - *Android (Kotlin / Java / XML):* `OkHttp` (`CertificatePinner`, `ConnectionSpec`), `network_security_config.xml` (`<pin-set>`, `<trust-anchors>`), `Conscrypt`, `jdk.tls.namedGroups`, `KeyStore` / `KeyPairGenerator`, `build.gradle*`.

- **Quantum-vulnerable vs safe:**
  - *Urgent review (Do now — Pinning & 2027 CA rotation):* Hardcoded intermediate/root certificate pins (`CertificatePinner`, `<pin-set>`, `TrustKit`, `react-native-ssl-pinning`, custom `URLSession` delegates). Windows Trusted Root Program (Feb 23, 2027) and Chrome/Edge (Mar 15, 2027) plan to reject chains containing P-256 CA keys (`last checked: 2026-12-26, source: https://blog.cloudflare.com/`). Because mobile apps cannot update pinned trust anchors instantly, P-256 intermediate pins risk outages when CAs rotate.
  - *Vulnerable (Do now — HNDL):* Classical TLS 1.2-only policies (`ConnectionSpec` overrides), app-layer RSA/ECDH encryption or key wrapping (`SecKeyCreateEncryptedData`, `rsa.encrypt`, `react-native-rsa-native`).
  - *Vulnerable (Plan / Flexible):* Device-key signing (`P256`/`Ed25519`/`SecKeyCreateRandomKey`), JWT signing, attestation tokens — keep algorithms configurable and plan `ML-DSA-65` for long-lived signatures.
  - *Safe (Ignore):* Symmetric encryption (`AES-256-GCM`), hashing (`SHA-256`), password hashing (`bcrypt`/`argon2`), OS keystore/keychain storage of symmetric keys.

- **Platform TLS behavior & asymmetry:**
  - *iOS:* Modern Apple OS networking (`URLSession`, `Network.framework`) offers hybrid `X25519MLKEM768` in TLS 1.3 by default and falls back cleanly on classical servers (verify exact minimum iOS release in Apple developer docs; `last checked: 2026-12-26, source: https://developer.apple.com/documentation/cryptokit`).
  - *Android:* Chrome and Android WebView negotiate `X25519MLKEM768` by default, while standard app sockets (`OkHttp` / `HttpsURLConnection` via system `Conscrypt`) may not advertise it by default for middlebox compatibility. For HNDL protection on API calls, evaluate `System.setProperty("jdk.tls.namedGroups", "X25519MLKEM768,X25519,secp256r1")` or bundled `org.conscrypt:conscrypt-android` (verify exact version, `minSdk` behavior, and Play System Update coverage) behind a staged feature flag (`last checked: 2026-12-26, source: https://github.com/google/conscrypt`).

- **App-layer PQC replacements:**
  - *React Native / Hermes:* Avoid pure-JS lattice implementations (slow and memory-heavy). Use native JSI modules such as `react-native-quick-crypto` (Nitro Modules + OpenSSL, supports `ML-KEM`, `ML-DSA`, and `SLH-DSA`; verify exact release version and audited status). Because it compiles native C++ code, it requires **Expo Development Builds** (`expo prebuild` / `run:ios` / `run:android`) and will not work in standard Expo Go (`last checked: 2026-12-26, source: https://github.com/margelo/react-native-quick-crypto`).
  - *iOS Native:* `CryptoKit` and `SecureEnclave` provide `MLKEM768`, `MLKEM1024`, `XWingMLKEM768X25519`, `MLDSA65`, and `MLDSA87` (verify minimum iOS deployment target in Apple docs; `last checked: 2026-12-26, source: https://developer.apple.com/documentation/cryptokit`).
  - *Performance & payload sizing:* `ML-DSA-65` signatures (> 3 KB) and `ML-KEM-768` ciphertexts (~1 KB) are significantly larger than classical keys/signatures. Measure p95 TLS handshake latency, JSI buffer overhead, and corporate/cellular middlebox drop rates during staged rollout.

- **Not checkable from static repo scans (put in `NOT CHECKED`):**
  - Actual OS / `Conscrypt` / Play System Update versions on end users' devices.
  - Closed-source third-party SDKs (payments, analytics, crash reporting, auth) and their internal pinning.
  - Live CDN / API gateway TLS negotiation (run `scripts/check_tls.py <api-host>` with OpenSSL 3.5+ to verify `X25519MLKEM768` and check for `p256_ca_warning`).
