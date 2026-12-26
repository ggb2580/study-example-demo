# Socket 简单通信 Demo

## 一、功能说明

实现一个最基础的 TCP Socket 通信：客户端发送一条消息给服务端，服务端收到后回复一条消息给客户端。

- 服务端：`ServerSocket` 监听 8000 端口，`accept()` 接收连接，读一行、写一行
- 客户端：`Socket` 连接 127.0.0.1:8000，写一行、读一行

---

## 二、核心 API 速览

| API | 作用 |
|-----|------|
| `new ServerSocket(port)` | 创建服务端，绑定端口并监听 |
| `serverSocket.accept()` | 阻塞等待客户端连接，返回**已连接的 Socket** |
| `new Socket(host, port)` | 客户端发起连接 |
| `socket.getInputStream()` | 获取输入流（读数据） |
| `socket.getOutputStream()` | 获取输出流（写数据） |
| `BufferedReader.readLine()` | 读一行（阻塞，直到读到 `\n` 或流结束） |
| `PrintWriter(out, true)` | 写数据，`true` 表示 `println` 后自动 flush |

---

## 三、代码

### Server.java

```java
package com.netty.io.socket.test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Server {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(8000)) {
            System.out.println("服务端启动~~~");

            // accept() 只调用一次，返回值必须接住
            Socket socket = serverSocket.accept();
            System.out.println("客户端已连接: " + socket.getRemoteSocketAddress());

            // 读客户端消息
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String line = br.readLine();
            System.out.println("收到客户端信息: " + line);

            // 回复客户端
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            writer.println("你好 客户端");
            System.out.println("已回复客户端");

        } catch (Exception e) {
            e.printStackTrace();   // 不要吞异常！
        }
    }
}
```

### Client.java

```java
package com.netty.io.socket.test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("127.0.0.1", 8000)) {
            System.out.println("客户端启动~~~");

            // 发送消息
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            writer.println("你好 服务端");

            // 读服务端回复
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String line = br.readLine();
            System.out.println("收到服务端信息: " + line);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

---

## 四、运行方式

1. 先启动 `Server`（控制台打印"服务端启动~~~"）
2. 再启动 `Client`

预期输出：

**Server 控制台**
```
服务端启动~~~
客户端已连接: /127.0.0.1:xxxxx
收到客户端信息: 你好 服务端
已回复客户端
```

**Client 控制台**
```
客户端启动~~~
收到服务端信息: 你好 客户端
```

---

## 五、常见踩坑

### 坑1：`accept()` 返回值没接住

```java
// ❌ 错误
Socket socket = new Socket();   // 空 Socket，未连接
serverSocket.accept();          // 返回值被丢弃

// ✅ 正确
Socket socket = serverSocket.accept();
```

`accept()` 返回的才是**和客户端建立连接的那个 Socket**，后续读写都要用它。

### 坑2：`accept()` 调用多次

```java
// ❌ 错误
Socket socket = serverSocket.accept();
serverSocket.accept();   // 多余！会阻塞等第二个客户端
```

`accept()` 是阻塞的，多写一次会卡死，后续代码永远执行不到。

### 坑3：`catch (Exception e){}` 空块吞异常

异常被吞掉后，只看到"卡住/没反应"，看不到真正原因。

```java
// ❌ 错误
} catch (Exception e) {}

// ✅ 正确
} catch (Exception e) {
    e.printStackTrace();
}
```

### 坑4：端口被旧进程占用

`new ServerSocket(8000)` 抛 `BindException`，被空 catch 吞掉，看起来"启动了"其实是旧进程在响应。

排查：
```bash
# Windows
netstat -ano | findstr :8000
# Linux/Mac
lsof -i :8000
```

### 坑5：`PrintWriter` 没 flush

```java
// ❌ 不会自动 flush
PrintWriter writer = new PrintWriter(socket.getOutputStream());
writer.println("hello");

// ✅ 用 true 开启 autoFlush（对 println 有效）
PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
writer.println("hello");
```

### 坑6：`readLine()` 阻塞

`readLine()` 读到 `\n` 或 `\r\n` 才返回。如果对方没发换行符，会一直阻塞。用 `println()` 发送自带换行符，一般没问题。

如果怕无限阻塞，可以设置超时：
```java
socket.setSoTimeout(5000);  // 5 秒
```

---

## 六、关键点总结

1. **`accept()` 只调一次，返回值必须接住**
2. **读用 `BufferedReader.readLine()`，写用 `PrintWriter(out, true) + println()`**
3. **不要吞异常，至少 `printStackTrace()`**
4. **端口被占用先 `netstat` 查旧进程**
5. **两边编码统一用 `StandardCharsets.UTF_8`**
6. **用 try-with-resources 自动关闭资源**

---

## 七、延伸思考

- `readLine()` 返回 `null` 表示对端关闭连接（EOF）
- 想要**非阻塞**读写，用 `socket.setSoTimeout()` 或 Java NIO
- 想要**多次通信**，在 server 里用 `while(true) { Socket s = accept(); ... }` 接多个客户端
- 想判断"有没有下一条"，本质要靠**协议**（EOF / 分隔符 / 长度前缀），`BufferedReader` 本身没有 `hasNext()`