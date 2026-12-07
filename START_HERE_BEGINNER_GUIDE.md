# CN LAB — BEGINNER-FRIENDLY GUIDE (Experiments 1–19)

This package keeps the complete Java programs, but explains each one in simple steps.
**Start with this file before opening any `.java` file.**

## How to run any Java program (Windows / VS Code)

1. Extract the ZIP.
2. Open the `CN_Lab_Corrected` folder in VS Code.
3. Open Terminal → New Terminal.
4. Check Java:
   ```powershell
   java -version
   javac -version
   ```
5. Go to the experiment folder, compile, then run:
   ```powershell
   cd .\Q01_Line_Encoding
   javac LineEncoding.java
   java LineEncoding
   ```
6. For client/server experiments, open **two terminals**. Start the server/receiver first; run the client/sender in the second terminal.

**Remember:** `javac FileName.java` compiles source code. `java ClassName` runs it. Do not add `.java` after the class name in the run command.

---

# Understand the programs before reading the code

## Experiment 1 — Digital Line Encoding
**File:** `Q01_Line_Encoding/LineEncoding.java`

**In simple words:** It takes a string of 0s and 1s and draws how each encoding technique represents those bits as voltage levels.

**Program flow:**
1. Display the seven encoding choices.
2. Read the bit string (example: `10110010`).
3. For each technique, convert every bit into voltage level(s).
4. Print a text-based waveform.

**Remember:** The main logic is a loop that reads one bit at a time. Each encoding has a different rule for deciding the signal level or transition.

**Run:**
```powershell
cd .\Q01_Line_Encoding
javac LineEncoding.java
java LineEncoding
```
Choose `8` to display all techniques.

## Experiment 2 — Network setup, diagnostic commands and VLAN
**No Java program.** This is a Windows command + Packet Tracer practical.

**In simple words:** Configure devices, check whether they can communicate, and divide a switch into VLAN 30 and VLAN 40.

**Steps:** Set IP addresses → connect devices → create VLANs → assign switch access ports → configure trunk → configure router subinterfaces → ping between devices.

**Commands to remember:**
- `ipconfig /all`: view local IP configuration.
- `ping <IP>`: test reachability.
- `arp -a`: view IP-to-MAC mappings.
- `tracert <host>`: show route hops.
- `nslookup <domain>`: query DNS.
- `netstat -an`: show connections/listening ports.
- `route print`: show routing table.
- `show vlan brief`: verify VLANs on switch.
- `show interfaces trunk`: verify trunk.

## Experiment 3 — Hamming Code
**File:** `Q03_Hamming_Code/HammingCode.java`

**In simple words:** Add parity bits to data, optionally damage one bit, then use parity checks to find and repair the damaged bit.

**Program flow:**
1. Read a character or 7-bit data.
2. Convert it into 7 data bits.
3. Reserve parity positions 1, 2, 4 and 8.
4. Calculate the four even-parity bits.
5. Print the 11-bit codeword.
6. Optionally flip one bit.
7. Recalculate parity to get the syndrome.
8. If syndrome is non-zero, flip that position back.
9. Extract the original 7 data bits.

**Important:** This is Hamming code for **7 data bits + 4 parity bits = 11 bits**, not Hamming(7,4).

**Run:**
```powershell
cd .\Q03_Hamming_Code
javac HammingCode.java
java HammingCode
```
Test with character `H` and error position `5`.

## Experiment 4 — CRC
**File:** `Q04_CRC/CrcCheck.java`

**In simple words:** The sender calculates a remainder and attaches it to the data. The receiver divides again to check whether the data changed.

**Program flow:**
1. Read data bits.
2. Select a generator bit pattern.
3. Append zero bits equal to generator length minus one.
4. Perform XOR division.
5. Append the remainder to the original data.
6. Receiver divides the transmitted frame.
7. Zero remainder means no error was detected.

**Remember:** XOR is the subtraction operation used in modulo-2 division. CRC detects errors; it does not repair the damaged data.

**Run:**
```powershell
cd .\Q04_CRC
javac CrcCheck.java
java CrcCheck
```

## Experiment 5 — Stop-and-Wait ARQ
**Files:** `Q05_Stop_and_Wait/SawReceiver.java`, `SawSender.java`

**In simple words:** Sender sends one message and waits for an ACK. If the ACK does not arrive before timeout, it sends the same frame again.

**Sender flow:** Read message → attach sequence number 0/1 → send → wait for ACK → on timeout retransmit → after ACK toggle sequence number.

**Receiver flow:** Receive frame → check sequence number → accept new frame → send ACK → ignore duplicate data but ACK it again.

**Run in two terminals:**
```powershell
# Terminal 1
cd .\Q05_Stop_and_Wait
javac SawReceiver.java SawSender.java
java SawReceiver
```
```powershell
# Terminal 2
cd .\Q05_Stop_and_Wait
java SawSender
```
Type messages and finish with `EXIT`.

## Experiment 6 — Go-Back-N ARQ
**Files:** `Q06_Go_Back_N/GbnReceiver.java`, `GbnSender.java`

**In simple words:** Sender can send a group (window) of frames without waiting after every frame. If one frame is lost, sender goes back and retransmits that frame and later outstanding frames.

**Sender flow:** Fill the sending window → receive cumulative ACKs → slide window forward → on timeout resend outstanding frames from the oldest unacknowledged frame.

**Receiver flow:** Accept only the next expected frame → discard out-of-order frames → send cumulative ACK for the next expected sequence.

**Formula:** Maximum sender window = `2^m - 1`, where `m` is sequence-number bits.

**Run in two terminals:**
```powershell
# Terminal 1
cd .\Q06_Go_Back_N
javac GbnReceiver.java GbnSender.java
java GbnReceiver
```
```powershell
# Terminal 2
cd .\Q06_Go_Back_N
java GbnSender
```

## Experiment 7 — Selective Repeat ARQ
**Files:** `Q07_Selective_Repeat/SrReceiver.java`, `SrSender.java`

**In simple words:** Sender sends multiple frames. Receiver can keep correct frames even if an earlier frame is missing. Sender retransmits only the missing frame.

**Sender flow:** Send frames within window → track ACK for each frame → retransmit only timed-out frames → move window when earlier frames are acknowledged.

**Receiver flow:** Accept frames inside receive window → buffer out-of-order frames → ACK each frame → deliver buffered frames in order when possible.

**Formula:** Window size ≤ `2^(m-1)`.

**Run in two terminals:**
```powershell
# Terminal 1
cd .\Q07_Selective_Repeat
javac SrReceiver.java SrSender.java
java SrReceiver
```
```powershell
# Terminal 2
cd .\Q07_Selective_Repeat
java SrSender
```

## Experiment 8 — OSPFv2
**No Java program.** Configure the three-router topology in Cisco Packet Tracer.

**In simple words:** Routers share link-state information, build a map of the network, then use Dijkstra's algorithm to choose the lowest-cost path.

**Steps:** Build topology → assign interface IPs → `no shutdown` interfaces → configure `router ospf 1` → set router ID → advertise each connected network in `area 0` → verify neighbors and routes.

**Verification commands:** `show ip ospf neighbor`, `show ip route ospf`, `show ip protocols`.

## Experiment 9 — RIPv2
**No Java program.** Configure the three-router chain in Cisco Packet Tracer.

**In simple words:** Routers tell neighbors how many router-hops away a network is. The route with the lowest hop count is preferred.

**Steps:** Build topology → assign IP addresses → enable interfaces → configure `router rip` → `version 2` → `no auto-summary` → add connected networks → verify learned routes.

**Verification commands:** `show ip route rip`, `show ip protocols`, `show ip rip database`.

## Experiment 10 — TCP greeting and file transfer
**Files:** `Q10_TCP_Greeting_File/TcpHelloServer.java`, `TcpHelloClient.java`

**In simple words:** Server waits for a connection. Client connects, exchanges greeting messages and sends a file. Server saves the received file.

**Server flow:** Create `ServerSocket` → wait using `accept()` → read client data → write bytes to a file → close connection.

**Client flow:** Create `Socket` → connect to server → exchange greeting → read file bytes → send bytes → close connection.

**Run in two terminals:**
```powershell
# Terminal 1
cd .\Q10_TCP_Greeting_File
javac TcpHelloServer.java TcpHelloClient.java
java TcpHelloServer
```
```powershell
# Terminal 2
cd .\Q10_TCP_Greeting_File
Set-Content sample.txt "Hello from client"
java TcpHelloClient sample.txt
```

## Experiment 11 — TCP arithmetic and trigonometric calculator
**Files:** `Q11_TCP_Calculator/CalcServer.java`, `CalcClient.java`

**In simple words:** Client sends a command such as `add 12 5`. Server calculates the answer and sends it back.

**Client flow:** Connect → read command → send command → display server response → repeat until `quit`.

**Server flow:** Listen → accept client → read command → split operation and numbers → calculate → send result.

**Try:** `add 12 5`, `mul 7 8`, `sqrt 144`, `sin 30`, `cos 60`, `tan 45`, `quit`.

**Important:** Trigonometric inputs in this program are in degrees (the server converts them to radians).

**Run server first, then client:**
```powershell
# Terminal 1
cd .\Q11_TCP_Calculator
javac CalcServer.java CalcClient.java
java CalcServer
```
```powershell
# Terminal 2
cd .\Q11_TCP_Calculator
java CalcClient
```

## Experiment 12 — TCP audio/video transfer
**Files:** `Q12_TCP_Media/MediaServer.java`, `MediaClient.java`

**In simple words:** Server lists media files. Client selects one. Server sends the file in chunks over TCP. Client saves it and checks SHA-256 hashes.

**Steps:** Put media files in `media_share` → start server → start client → choose filename → inspect downloaded file → compare hash status.

**Run:**
```powershell
# Terminal 1
cd .\Q12_TCP_Media
javac MediaServer.java MediaClient.java
java MediaServer
```
```powershell
# Terminal 2
cd .\Q12_TCP_Media
java MediaClient
```

## Experiment 13 — UDP file transfer
**Files:** `Q13_UDP_Reliable_File/UdpFileServer.java`, `UdpFileClient.java`

**In simple words:** Client splits a file into UDP datagrams. The application adds packet numbering, acknowledgements/retries and a CRC check so it can recover from packet loss.

**Sender flow:** Read file → split into chunks → number each chunk → send → wait for ACK → resend if needed → send end marker.

**Receiver flow:** Receive datagram → identify chunk number → store chunk → ACK it → rebuild file → verify CRC.

**Run:**
```powershell
# Terminal 1
cd .\Q13_UDP_Reliable_File
javac UdpFileServer.java UdpFileClient.java
java UdpFileServer
```
```powershell
# Terminal 2
cd .\Q13_UDP_Reliable_File
Set-Content sample.txt "UDP file test"
java UdpFileClient sample.txt
```

## Experiment 14 — Wireshark packet analysis
**No Java program.**

**In simple words:** Capture network traffic and expand packet layers to inspect their header fields.

**Steps:** Open Wireshark → choose active interface → start capture → generate traffic (ping / website / DNS lookup) → stop capture → select a packet → expand Ethernet, IPv4, TCP or UDP.

**Display filters:** `arp`, `icmp`, `dns`, `tcp`, `udp`, `tcp.flags.syn == 1`, `udp.port == 53`.

**Remember:** Display filter filters packets already captured. Capture filter limits packets collected in the first place.

## Experiment 15 — Subnetting and IP addressing
**No Java program.** Use Cisco Packet Tracer.

**In simple words:** Divide one large IP network into smaller networks, assign addresses and test communication.

**Example:** `192.168.50.0/24` divided into four `/26` networks:
- Mask: `255.255.255.192`
- Each subnet: 64 total addresses, 62 usable hosts
- Network IDs: `.0`, `.64`, `.128`, `.192`
- Broadcasts: `.63`, `.127`, `.191`, `.255`

**Formula:** usable hosts = `2^(host bits) - 2` for ordinary IPv4 subnets.

## Experiment 16 — DNS lookup
**File:** `Q16_DNS_Lookup/DnsLookup.java`

**In simple words:** Program asks the DNS system to resolve a domain to an IP address, and can also perform reverse lookup.

**Program flow:** Read domain/IP → call Java `InetAddress` lookup method → print resolved address or hostname → handle lookup failure.

**Run:**
```powershell
cd .\Q16_DNS_Lookup
javac DnsLookup.java
java DnsLookup
```
DNS results require internet/network access and may differ.

## Experiment 17 — Packet header analyzer
**File:** `Q17_Packet_Header_Analyzer/PacketHeaderAnalyzer.java`

**In simple words:** Program reads sample packet bytes and extracts header values such as MAC addresses, IP addresses, ports and protocol.

**Program flow:** Read byte array → identify Ethernet fields → check EtherType → parse IPv4 header → read protocol number → if TCP/UDP, parse transport header → print decoded values.

**Important Java detail:** `byte & 0xFF` converts a signed Java byte to an unsigned number (0–255).

**Run:**
```powershell
cd .\Q17_Packet_Header_Analyzer
javac PacketHeaderAnalyzer.java
java PacketHeaderAnalyzer
```

## Experiment 18 — TCP multithreaded chat
**Files:** `Q18_TCP_Multithreaded_Chat/TcpChatServer.java`, `TcpChatClient.java`

**In simple words:** Server accepts many clients. Each connected client is handled separately. Messages can be broadcast or sent privately.

**Server flow:** Listen → accept client → start a handler thread → read messages → broadcast or route private messages → remove client on disconnect.

**Client flow:** Connect → start a thread to receive messages → read keyboard input → send messages to server.

**Commands:** `/list`, `/msg username message`, `/quit`.

**Run server first:**
```powershell
# Terminal 1
cd .\Q18_TCP_Multithreaded_Chat
javac TcpChatServer.java TcpChatClient.java
java TcpChatServer
```
Open another terminal (and more terminals for more users):
```powershell
cd .\Q18_TCP_Multithreaded_Chat
java TcpChatClient
```

## Experiment 19 — UDP multithreaded chat
**Files:** `Q19_UDP_Multithreaded_Chat/UdpChatServer.java`, `UdpChatClient.java`

**In simple words:** Clients send UDP datagrams to a server. Server remembers each client's address and forwards messages to other clients.

**Server flow:** Receive datagram → decode command → register/remove client or forward message → send reply datagrams.

**Client flow:** Send JOIN → start receiving thread → send chat messages / list request / leave.

**Run server first:**
```powershell
# Terminal 1
cd .\Q19_UDP_Multithreaded_Chat
javac UdpChatServer.java UdpChatClient.java
java UdpChatServer
```
Open another terminal for each client:
```powershell
cd .\Q19_UDP_Multithreaded_Chat
java UdpChatClient
```

---

# Five common Java socket terms (easy viva answers)

- `ServerSocket`: waits for TCP clients to connect.
- `Socket`: represents one TCP connection.
- `accept()`: waits until a client connects.
- `InputStream`: reads bytes coming from the other side.
- `OutputStream`: sends bytes to the other side.
- `DatagramSocket`: sends/receives UDP datagrams.
- `DatagramPacket`: carries UDP data plus address/port information.
- `Thread`: lets a task run concurrently.
- `start()`: starts a new thread; calling `run()` directly does not create a new thread.

# Common errors

- **`javac is not recognized`:** Install a JDK and add its `bin` folder to PATH; reopen terminal.
- **`Address already in use`:** Another server is using that port. Stop the earlier process or wait for it to close.
- **`Connection refused`:** Start the server first and check that both programs use the same port.
- **`File not found`:** Run from the experiment folder and check the filename/path.
- **Client waits forever:** Check that receiver/server is running and that firewall/network settings permit local traffic.

# Important note about code length

Experiments 5–7 and 10–13, 18–19 need real sender/receiver or client/server communication. Their code is longer because both sides, error handling, retransmission, file handling or multiple users must be implemented. For viva, learn the **program flow** above rather than memorizing every Java statement. The included `.java` files are the complete implementations; this guide is the simple explanation layer.
