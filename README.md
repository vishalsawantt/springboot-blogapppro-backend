# BlogAppPro – Spring Boot Backend

BlogAppPro is a robust **Spring Boot–based backend application** designed using **industry best practices**.  
It provides secure authentication, asynchronous communication, real-time notifications, and scalable integrations using modern backend technologies.

---

## 🚀 Features Overview

- Secure **JWT-based authentication**
- **MailSender-based email delivery** with Kafka integration
- **Email notification system** using Kafka
- **Two-Factor Authentication (2FA)** via SMS OTP
- **Apache Kafka** for asynchronous event processing
- **Firebase Admin SDK** for real-time push notifications
- **Cloudinary** for image and media storage
- Clean layered architecture (Controller, Service, Repository)

---

## 🔐 Authentication & Security

### JWT Authentication
- Stateless authentication using **JSON Web Tokens (JWT)**
- Token generation and validation handled centrally
- Role-based authorization support
- Secure configuration using environment variables

## 📧 Email Sending System (MailSender + Kafka)

- **Spring MailSender** is used to send emails
- Email requests are published to **Kafka topics**
- Kafka consumers process events and invoke MailSender
- Prevents blocking REST APIs during email sending
- Improves performance and scalability
- Used for:
  - Account verification emails
  - Notification emails
  - System alerts

### Two-Factor Authentication (2FA-SMS OTP)
- OTP-based SMS verification
- OTP generated on the backend
- Validated before allowing sensitive operations (like forget password)
- Improves overall application security

---

## 📧 Email Notification System (Kafka-based)

- Email sending is handled **asynchronously**
- Backend publishes email events to **Kafka topics**
- Dedicated Kafka consumer processes email events
- Prevents API blocking and improves performance
- Easily scalable for high traffic

---

## 📩 SMS OTP Service

- SMS OTP generation and validation
- Used for:
  - forget password
- Secure API key handling via environment variables

---

## 🔔 Real-Time Notifications (Firebase Admin SDK)

- Integrated **Firebase Admin SDK**
- Sends real-time push notifications to users
- Used for:
  - Account activity alerts
  - System notifications
- Firebase credentials are **never stored in the repository**

---

## 🖼️ Media Storage (Cloudinary)

- Image and media uploads handled using **Cloudinary**
- Secure upload using API keys from environment variables
- Used for:
  - Profile images
  - Blog media content
- No files stored on the application server

---

## 🧵 Apache Kafka Integration

- Used as a **message broker**
- Ensures loose coupling between services
- Handles:
  - Email sending
  - Notification events
- Improves reliability and scalability

---

## 🛠️ Tech Stack

- Java
- Spring Boot
- Spring Security
- JWT
- Two Factor(SMS OTP)
- Apache Kafka
- Firebase Admin SDK
- Cloudinary
- SMTP (Mail Sender)
- Maven


