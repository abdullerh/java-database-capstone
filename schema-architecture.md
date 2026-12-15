# Smart Clinic Management System – Architecture Design

## Section 1: Architecture Summary

The Smart Clinic Management System is a Spring Boot application built on a three-tier architecture: a Presentation layer, an Application layer, and a Data layer. It uses both MVC and REST controllers. The Admin and Doctor dashboards are rendered on the server with Thymeleaf templates, while modules such as appointments, the patient dashboard and patient records are exposed as REST APIs that return JSON, so web or mobile clients can use them. Every controller passes requests to a shared service layer, which holds the business logic and validation, and the service layer works with the data through repositories. The application uses two databases. MySQL stores structured, relational data (patients, doctors, appointments and admins) through Spring Data JPA entities. MongoDB stores flexible, document-based data (prescriptions) through Spring Data MongoDB. Keeping the layers separate makes the system easier to maintain, test, scale and deploy in containers.

## Section 2: Numbered Flow of Data and Control

1. **User interaction:** A user opens a Thymeleaf dashboard (such as AdminDashboard or DoctorDashboard), or a client calls a REST module (such as Appointments, PatientDashboard or PatientRecord).
2. **Request routing:** Spring Boot sends the HTTP request to the right controller. Thymeleaf controllers handle page requests, and REST controllers handle API calls.
3. **Service layer:** The controller passes the request to the service layer, which applies the business rules, validation and coordination. For example, it checks a doctor's availability before booking an appointment.
4. **Repository layer:** The service calls the right repository. MySQL repositories (Spring Data JPA) handle patients, doctors, appointments and admins, and the MongoDB repository (Spring Data MongoDB) handles prescriptions.
5. **Database access:** The repositories run queries against the databases. MySQL handles the relational tables and their constraints, and MongoDB handles the flexible document collections.
6. **Model binding:** The results are mapped into Java model classes. Records from MySQL become `@Entity` objects, and documents from MongoDB become `@Document` objects.
7. **Response to client:** For MVC requests, the controller adds the models to a Thymeleaf template, which renders HTML for the browser. For REST requests, the controller returns the models (or DTOs), and Spring serializes them to JSON in the HTTP response.
