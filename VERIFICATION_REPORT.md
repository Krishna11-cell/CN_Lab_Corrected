# Verification Report — Corrected CN Lab Codebook

## Compilation
- Java files included: 23
- Compilation result: **23/23 PASS**
- Compiler used during preparation: the environment's installed `javac`
- Generated `.class` files were removed after validation so the ZIP contains source only.

## Standalone smoke tests
| Experiment | Test | Result |
|---|---|---|
| 1 | Render all seven line codes for `10110010` | PASS |
| 3 | ASCII `H`, flip codeword bit 5, recover character | PASS |
| 4 | CRC-4, data `110010101`, clean frame | PASS |
| 17 | Decode built-in TCP and UDP packet samples | PASS |

## Local client/server smoke tests
| Experiment | Test | Result |
|---|---|---|
| 5 | Stop-and-Wait, zero simulated loss, one message | PASS |
| 6 | Go-Back-N, 3 sequence bits, 5 frames, zero loss | PASS |
| 7 | Selective Repeat, 3 sequence bits, 5 frames, zero loss | PASS |
| 10 | TCP greeting and file upload | PASS |
| 11 | TCP calculator: `add 12 5`, `sin 30` | PASS |
| 12 | TCP media transfer with SHA-256 verification | PASS |
| 13 | UDP file transfer with CRC-32 verification | PASS |
| 18 | TCP chat client join, broadcast, list and quit | PASS |
| 19 | UDP chat client join, broadcast, list and quit | PASS |

## Important exact Hamming test
- Input type: ASCII
- Character: `H`
- 7-bit data: `1001000`
- Number of parity bits: `4`
- Codeword length: `11`
- Transmitted codeword: `00110010000`
- Injected error position: `5`
- Syndrome: `5`
- Corrected codeword: `00110010000`
- Recovered character: `H`

## Scope limitations
- Experiments 2, 8, 9, 14 and 15 are network-tool / Packet Tracer / Wireshark exercises, not Java programs. The run guide contains the relevant procedures and configurations.
- Public DNS answers depend on current DNS/network access and were not treated as deterministic test output.
- Packet Tracer topologies and Wireshark captures must be verified on the user's actual machine and lab setup.
- Random-loss protocol demonstrations are stochastic; the smoke tests used zero loss for deterministic basic connectivity. Loss and retransmission behavior can be demonstrated by using the loss probabilities documented in the run guide.
