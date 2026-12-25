# Visual overhaul verification on DEFNOTEAN

Each result applies to the recorded checkout. Times are rounded to whole seconds.
Local logs and manifests are in `artifacts/review/vps/<receipt>/`. A gallery pass
covers its declared assertions. See [the visual audit](2026-12-25-visual.md) for the limits of each review.

| Candidate | Suite | Status | Seconds | Receipt |
|---|---|---|---:|---|
| `278d445ca62050156ba8ad01068f8238935b7a6b` | build | failed | 100 | `0f5d784b-afd6-467b-a273-523dd68aefd8` |
| `c4b9762db93186572d03620e27c8d4d58c5b2ae0` | inscription-gallery | passed | 29 | `98677b18-6a3b-4250-b836-19e8e099e6ac` |
| `638c3482fe28ac11358f728da8c9a2aadd38f1f0` | regalia-gallery | failed | 12 | `d57b6666-9998-42bd-a4c4-311b63173777` |
| `fde0816f8128a088f06407022cd1a4c3e3fdd005` | regalia-gallery | passed | 60 | `6dc3fe19-aaa8-4e32-b897-200229588164` |
| `0ebc6760554077c5b498b20467530a78aa787e07` | regalia-gallery | passed | 60 | `00c2e19d-0369-453e-96c0-16469708f2ce` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | facade-gallery | passed | 34 | `22ccb2df-ad02-4081-83be-19238780ac49` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | inscription-gallery | passed | 27 | `8bb862d7-c5c3-4925-b1a7-17e54eed466e` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | regalia-gallery | passed | 54 | `fdad2eab-d782-4de8-a22b-9c9efc634a9d` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | area-items-crafting | passed | 110 | `f458ff0e-4321-47d6-8042-93b6a20aa727` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | area-regions-worldgen | failed | 100 | `c9bd63e3-03c7-44cc-bbf1-e2b482e0d284` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | area-combat-bosses | passed | 588 | `96616f75-824d-4ebb-8294-4337474f8161` |
| `4cc8b22061baac1ae9594b7d0e83c3cc88592969` | area-regions-worldgen | passed | 435 | `362e83c0-23ef-447e-a1e2-5280a7cb3db9` |
| `7127169b9da0517b80841910eb459462ffb4a097` | regalia-gallery | passed | 54 | `0f7ba616-d281-4f7b-aba4-3bdfad7caf14` |
| `7127169b9da0517b80841910eb459462ffb4a097` | treasury-gallery | failed | 24 | `747a8570-e01a-4e6b-a7ed-d6f37a6d63e5` |
| `7127169b9da0517b80841910eb459462ffb4a097` | area-items-crafting | passed | 109 | `1deb5edc-01ca-4bd3-baa1-0270e7ca0131` |
| `bc49f38f9c475482f4ffe49252c3b0834182cd52` | treasury-gallery | passed | 42 | `44ee063c-6965-46e0-a7f3-7a3cbcb8a03b` |
| `bc49f38f9c475482f4ffe49252c3b0834182cd52` | facade-gallery | passed | 41 | `82f0270c-3657-4bc3-9525-6b602ce6d486` |
| `bc49f38f9c475482f4ffe49252c3b0834182cd52` | coop-trials | passed | 65 | `ba974d01-2d34-4f95-adcf-8552aa4da63c` |
| `c4981339894cc3b899ad777aa87a33f5577478fc` | treasury-gallery | passed | 52 | `9a42c429-68e8-4343-a2c8-8d6ddfd8822e` |
| `c4981339894cc3b899ad777aa87a33f5577478fc` | regalia-gallery | passed | 54 | `ab641466-9f4a-4c6f-85d8-4b68b294543b` |
| `c4981339894cc3b899ad777aa87a33f5577478fc` | facade-gallery | passed | 41 | `fa0db9a4-6adf-4ad4-ac70-3571a43953ee` |
| `c4981339894cc3b899ad777aa87a33f5577478fc` | coop-trials | passed | 64 | `c0b29a0e-7092-4abd-9c7f-38d2ca4430d4` |
| `1a0eaace7042565432fbff15dba297f3cdbfe4f5` | regalia-gallery | passed | 54 | `49c6b4d8-0470-4722-9b3b-65e87d8a7a82` |
| `1a0eaace7042565432fbff15dba297f3cdbfe4f5` | treasury-gallery | passed | 77 | `a6082219-ca22-4fd9-83f3-adfdc2c94dd8` |
| `fe536b19aa100ca6d660d5c5a21f57b88b5af5e7` | regalia-gallery | passed | 74 | `f02d8ab7-a501-477e-b36e-4acccead075c` |
| `fe536b19aa100ca6d660d5c5a21f57b88b5af5e7` | treasury-gallery | passed | 77 | `b67cb32d-3979-44ee-9074-dd1f19cdeeff` |
| `6831a102beb3741c82466b06c34fa66f6bc6e70c` | regalia-gallery | passed | 82 | `b74728d3-d3be-4872-97f5-d8f4e37730f0` |
| `6831a102beb3741c82466b06c34fa66f6bc6e70c` | shrine-sanctuary | passed | 86 | `eef4291c-db11-49c0-9e52-3f363eaff861` |
| `6831a102beb3741c82466b06c34fa66f6bc6e70c` | oathbound-knights | passed | 167 | `b237814c-1a11-405e-bd16-4a6d499fa27a` |
| `e737aa20c6c799833262b8b766748de4bd8470b7` | regalia-gallery | passed | 82 | `ebe263c7-f371-4f12-9008-7f05a6f3faea` |
| `e737aa20c6c799833262b8b766748de4bd8470b7` | area-combat-bosses | failed | 412 | `d4581bcc-7753-42bf-afd2-a81d7b61d6ed` |
| `027791615bce418410d729e7f774136acfb11348` | regalia-gallery | passed | 94 | `d8800e64-050a-4c75-96be-f3fb33b26936` |
| `027791615bce418410d729e7f774136acfb11348` | area-combat-bosses | failed | 212 | `71bdc5b6-ef7c-4f35-b1d2-694c5b0bd1e7` |
| `3811f375f89fb78b7ffdcd6376110a7b161bac44` | area-combat-bosses | passed | 596 | `b76006af-ea4b-4b44-8bb1-8c9ae22d8826` |
| `9ad3e960b93c4f471bfbb595b16f780c6e0fdd51` | inscription-gallery | passed | 48 | `41d21e5f-0723-4bc1-b24e-3b96825c5868` |
| `9ad3e960b93c4f471bfbb595b16f780c6e0fdd51` | structure-gallery-a | passed | 3021 | `a8351411-6368-4390-a6ae-f7cdbdcc491d` |
| `9ad3e960b93c4f471bfbb595b16f780c6e0fdd51` | structure-gallery-b | passed | 2823 | `9f3bd7a2-efa9-42d7-a574-9d08a8ecac40` |
| `d179212c5a16a8f40fe611267826793f82f40340` | treasury-gallery | passed | 178 | `c5474619-cdbd-4102-822f-30aad92dd19b` |
| `d179212c5a16a8f40fe611267826793f82f40340` | inscription-gallery | passed | 79 | `e39dbb84-b02d-4443-9264-87529b9e54f8` |
| `d179212c5a16a8f40fe611267826793f82f40340` | area-items-crafting | passed | 144 | `a57ac7c7-d03e-4a17-b5fb-c9ef1f50a685` |
| `11439c66c00c6cd757938d7c454260b311a88449` | regalia-gallery | passed | 139 | `406ffd47-d5b7-4222-8884-9e3790397ccf` |
| `11439c66c00c6cd757938d7c454260b311a88449` | treasury-gallery | passed | 160 | `04bdf2c4-dafc-4713-9606-7e5b19f46ab9` |
| `762aee44b32b352be92b5ab6b52b2c4d5230af38` | regalia-gallery | passed | 183 | `f1c0ad24-a440-4fb1-a30c-a90a434574a1` |
| `762aee44b32b352be92b5ab6b52b2c4d5230af38` | treasury-gallery | passed | 166 | `786a871b-c135-4cc7-8e73-d4c431eaf2dd` |
| `da82ed2290792dd884d31f5d6e2355e23d9d9b52` | school-forms | passed | 187 | `100bafa5-6a79-45d5-a6ae-d83de9d43bbd` |
| `c7119383e382fd4bed9f140ae61e65271b6cf1c4` | school-forms | passed | 187 | `80cef42d-25ae-4b1c-bb96-6c859e9fec60` |
| `c7119383e382fd4bed9f140ae61e65271b6cf1c4` | area-combat-aura | passed | 495 | `ffe802dd-09e5-4ab9-8aa5-c8d195429586` |
| `b9eca03b1c586cc9b1439edf2728a7a479e614fd` | school-forms | passed | 178 | `23c74a40-56bd-42c4-ac03-15a147404be7` |
