# **Conversation Client**

## **Table of Contents**
- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
  - [High-Level Architecture Diagram](#high-level-architecture-diagram)
  - [Workflow Explanation](#workflow-explanation)
- [gRPC and Protocol Buffers](#grpc-and-protocol-buffers)
- [Technology Stack](#technology-stack)
- [Build and Deployment](#build-and-deployment)
  - [Client Service](#client-service)
  - [Server Service](#server-service)
- [How to Use](#how-to-use)

---

## **Overview**

The Conversation Client project enables a sophisticated query-response interaction using **AWS Lambda**, **AWS Bedrock LLM**, and **Ollama API**. It employs **gRPC and Protocol Buffers** for efficient communication between the **Server Service** and **AWS Lambda**. The conversation is orchestrated by a **Client Service** that interacts with the **Server Service**, and all interactions are logged for later analysis.

---

## **Features**
1. **Client-Server Architecture**:
   - A local **Client Service** interacts with a **Server Service** deployed on AWS.
   
2. **gRPC Integration**:
   - The Server communicates with AWS Lambda using **gRPC and Protocol Buffers** for efficient serialization and deserialization.
   
3. **AWS Bedrock LLM**:
   - The Lambda function invokes **Bedrock LLM** to generate dynamic responses.
   
4. **Ollama API Integration**:
   - Local Ollama Server (hosted on port `1134`) enhances the response with conversational AI capabilities.

5. **Timed Conversations**:
   - The conversation between the Client and the Server continues for **10 minutes**.

6. **Logging**:
   - All interactions are logged in a text file.

---

## **System Architecture**

### **High-Level Architecture Diagram**

```plaintext
+------------------+                   +--------------------+                    +-----------------+
|   Client Service |   HTTP Request    |   Server Service   |  gRPC (Protobuf)   |    AWS Lambda   |
|     (Docker)     | --------------->  |    (Dockerized,    | --------------->   |  (Bedrock LLM)  |
+------------------+                   | Deployed on AWS)   |                    +-----------------+
         ^                             +--------------------+
         |                                     |
         |                                     v
         |                             +----------------+
         |                             | AWS Bedrock LLM |
         |                             +----------------+
         |
         v
+-------------------+
|    Ollama Server  |
|  (Local on port   |
|       1134)       |
+-------------------+
```
---
### **Workflow Explanation**

1. **Client Service**:
   - Sends an HTTP POST request to the Server Service with a query.
   - Forwards AWS Bedrock’s reply to the local **Ollama Server** for conversational AI enhancement.
   - Logs responses in a text file and sends the final reply back to the client.

2. **Server Service**:
   - Deployed on **AWS ECS** and running a Docker container.
   - Receives HTTP requests from the Client Service.
   - Converts the query into a **gRPC (Protocol Buffers)** message.
   - Sends the serialized gRPC message to an **AWS Lambda** function.

3. **AWS Lambda**:
   - Invokes **AWS Bedrock LLM** to generate responses.
   - Sends the response back to the Server Service as a serialized **Protocol Buffers** message.

4. **Ollama Server**:
   - Enhances the response from AWS Bedrock LLM.
   - Sends the final reply back to the Client Service.
    gRPC and Protocol Buffers

### **gRPC and Protocol Buffers**

#### **What is gRPC?**
- gRPC is a high-performance, open-source RPC framework.
- It uses **HTTP/2** for transport and **Protocol Buffers (protobuf)** for message serialization.
- gRPC enables efficient communication between microservices.

#### **What are Protocol Buffers?**
- Protocol Buffers are a language-neutral, platform-neutral mechanism for serializing structured data.
- They are smaller and faster than traditional text-based serialization formats like JSON or XML.

#### **How It Works in This Project**
1. The **Server Service** uses Protocol Buffers to serialize queries into gRPC messages before sending them to the **AWS Lambda** function.
2. The **Lambda function** deserializes the message, processes it using **AWS Bedrock**, and serializes the response back to the **Server Service**.
3. The **Server Service** then sends the response back to the **Client Service**, completing the interaction.

---

### **Technology Stack**

| **Component**         | **Technology Used**          |
|------------------------|------------------------------|
| **Programming Language** | Scala 2.13                  |
| **Web Framework**       | Akka HTTP                   |
| **Serialization**       | gRPC + Protocol Buffers     |
| **AI Integration**      | AWS Bedrock LLM, Ollama API |
| **Containerization**    | Docker                      |
| **Cloud Deployment**    | AWS ECS, ECR, Lambda        |
| **Logging**             | SLF4J, Logback             |

### **Build and Deployment**

#### **Client Service**
1. **Build and run locally**:
    ```bash
    sbt clean compile assembly
    docker build -t client-service .
    docker run -d -p 9000:9000 client-service
    ```

---

#### **Server Service**
1. **Build the Server Service**:
    ```bash
    sbt clean compile assembly
    docker build -t server-service .
    ```

2. **Push to AWS ECR**:
    ```bash
    aws ecr get-login-password --region <region> | docker login --username AWS --password-stdin <ecr-repo-url>
    docker tag server-service:latest <ecr-repo-url>/server-service:latest
    docker push <ecr-repo-url>/server-service:latest
    ```

3. **Deploy to AWS ECS**:
   - Create a **Task Definition** in AWS ECS with the `server-service` Docker image.
   - Launch the service in a **cluster**.

---

### **How to Use**

1. **Start the Client and Server services**.
2. **Send a POST request** to the Client Service at `http://localhost:9000/conversation`:
    ```json
    {
      "query": "What is the weather today?"
    }
    ```
3. The **Server Service** will process the query and return a response after invoking **AWS Lambda** and **Ollama API**.

## **Author**

**Bhavya Batta**  
**Email**: [bbatt@uic.edu](mailto:bbatt@uic.edum)
**video**:[demo video link](https://youtu.be/ZCeRd2YMEmw)
