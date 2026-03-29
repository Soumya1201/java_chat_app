# 💬 Java Swing Chat Application

## 🚀 Features

* Real-time multi-user chat
* Image sharing (.png, .jpg, .webp, .avif)
* File sharing (PDF, DOC, etc.)
* Modern dark UI with chat bubbles
* Timestamped messages
* Smooth auto-scrolling
* Executable JAR support

---

## 🛠️ Tech Stack

* Java
* Swing (UI)
* Socket Programming (TCP)

---

## ▶️ How to Run

### 1. Start Server

```bash
java server.ChatServer
```

### 2. Run Client

```bash
java -jar ChatApp.jar
```

### 3. Open multiple clients to chat

---

## 🌐 Networking

Update client connection:

```java
socket = new Socket("YOUR_IP_ADDRESS", 5000);
```

---

## 📦 Build JAR

```bash
javac server/*.java client/*.java
jar cfm ChatApp.jar manifest.txt -C . server -C . client
```

---



## 💼 Resume Project

A real-time chat application with media sharing and modern UI built using Java Swing and Socket Programming.



## 🌐 How to Connect with Others

1. One user runs the server:

   ```bash
   java server.ChatServer
   ```

2. Find IP address:

   ```bash
   ipconfig
   ```

3. Other users enter this IP when running client

4. Run client:

   ```bash
   java -jar ChatApp.jar
   ```
