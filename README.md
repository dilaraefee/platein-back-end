# 🍽️ Platein App – Backend

This is the backend layer of the Platein web application, responsible for handling meal uploads, nutritional data, and image-based meal recognition.

---

## 🚀 Getting Started

Follow the steps below to get the development server up and running:

### 1. Start Your MySQL Server
Make sure your MySQL server is running locally or remotely.

### 2. Configure Database Credentials
Update your MySQL credentials in the following files:
- `src/main/java/com/example/UploadMeal/SaveMealNutritionInfo.py`
- `src/main/resources/application.properties`

### 3. Initialize Meal Information
Run the following script to populate your database with meal data:
```bash
python src/main/java/com/example/UploadMeal/SaveMealNutritionInfo.py
```
### 4. Start the Meal Recognition Model
Spin up the prediction model for image-based meal recognition:
```bash
python src/main/java/com/example/imageRecognition/predict_endpoint.py
```
### 5. Build & Run the Backend
Finally, build and run the Spring Boot application:
```bash
mvn clean install
mvn spring-boot:run
```
[Spring framework documentation](https://docs.spring.io/spring-framework/reference/index.html)
