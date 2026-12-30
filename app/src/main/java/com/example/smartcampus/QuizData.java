package com.example.smartcampus;

import java.util.ArrayList;
import java.util.List;

public class QuizData {
    public static List<Question> getETIQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("What is Artificial Intelligence (AI)?", 
            new String[]{"A) A system that stores data only", "B) Simulation of human intelligence by machines", "C) Hardware device for networking", "D) Programming language"}, 1));
        questions.add(new Question("Which type of Machine Learning uses labeled data?", 
            new String[]{"A) Supervised Learning", "B) Unsupervised Learning", "C) Reinforcement Learning", "D) Deep Learning"}, 0));
        questions.add(new Question("Which component is important in Generative AI Transformers?", 
            new String[]{"A) Self-Attention Mechanism", "B) Routing Protocol", "C) Cache Memory", "D) Compiler"}, 0));
        questions.add(new Question("What does IoT stand for?", 
            new String[]{"A) Internet of Technology", "B) Internet of Things", "C) Interface of Technology", "D) Integration of Tools"}, 1));
        questions.add(new Question("Which device in IoT is used to detect physical conditions like temperature or light?", 
            new String[]{"A) Actuator", "B) Router", "C) Sensor", "D) Gateway"}, 2));
        questions.add(new Question("Which feature is a key characteristic of Blockchain?", 
            new String[]{"A) Centralized control", "B) Immutability", "C) Single user access", "D) Temporary storage"}, 1));
        questions.add(new Question("Which of the following is a type of Blockchain?", 
            new String[]{"A) Public Blockchain", "B) Private Blockchain", "C) Consortium Blockchain", "D) All of the above"}, 3));
        questions.add(new Question("Which technology overlays digital information onto the real world?", 
            new String[]{"A) Virtual Reality (VR)", "B) Augmented Reality (AR)", "C) Mixed Reality (MR)", "D) Quantum Computing"}, 1));
        questions.add(new Question("What is the main goal of Green Computing?", 
            new String[]{"A) Increase software cost", "B) Reduce energy consumption and environmental impact", "C) Improve gaming graphics", "D) Increase hardware production"}, 1));
        questions.add(new Question("What is Digital Forensics mainly used for?", 
            new String[]{"A) Data compression", "B) Investigating cyber crimes and collecting digital evidence", "C) Designing computer networks", "D) Developing software applications"}, 1));
        return questions;
    }

    public static List<Question> getCSSQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("What is the role of a web server in web architecture?", 
            new String[]{"A. Display web pages", "B. Store and send web pages to clients", "C. Design web pages", "D. Create CSS styles"}, 1));
        questions.add(new Question("What is the main difference between static and dynamic web pages?", 
            new String[]{"A. Static pages change automatically", "B. Dynamic pages are created using server-side scripts", "C. Static pages use databases", "D. Dynamic pages cannot use JavaScript"}, 1));
        questions.add(new Question("What does AJAX stand for?", 
            new String[]{"A. Asynchronous Java and XML", "B. Asynchronous JavaScript and XML", "C. Automatic JavaScript and XHTML", "D. Advanced JavaScript and XML"}, 1));
        questions.add(new Question("Which format is commonly used for data exchange in web applications?", 
            new String[]{"A. JSON", "B. HTML", "C. CSS", "D. XML"}, 0));
        questions.add(new Question("Which Python framework is commonly used for web development?", 
            new String[]{"A. Flutter", "B. Django", "C. Angular", "D. Bootstrap"}, 1));
        questions.add(new Question("AngularJS is mainly based on which architecture?", 
            new String[]{"A. MVC", "B. FIFO", "C. LIFO", "D. TCP/IP"}, 0));
        questions.add(new Question("Which directive is used for two-way data binding in AngularJS?", 
            new String[]{"A. ng-bind", "B. ng-model", "C. ng-show", "D. ng-click"}, 1));
        questions.add(new Question("Which AngularJS event is used when a mouse button is clicked?", 
            new String[]{"A. ng-mousedown", "B. ng-click", "C. ng-hover", "D. ng-select"}, 1));
        questions.add(new Question("Which React Hook is used to manage state in functional components?", 
            new String[]{"A. useState", "B. useEffect", "C. useContext", "D. useProps"}, 0));
        questions.add(new Question("Which function is commonly used in React to render lists of elements?", 
            new String[]{"A. filter()", "B. forEach()", "C. map()", "D. reduce()"}, 2));
        return questions;
    }

    public static List<Question> getMANQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("Which ancient Indian text written by Kautilya explains planning, taxation, and administration?", 
            new String[]{"A. Vedas", "B. Arthashastra", "C. Manusmriti", "D. Upanishads"}, 1));
        questions.add(new Question("Which of the following is NOT a function of management?", 
            new String[]{"A. Planning", "B. Organizing", "C. Staffing", "D. Advertising"}, 3));
        questions.add(new Question("Which principle of Scientific Management emphasizes cooperation between workers and management?", 
            new String[]{"A. Science, not rule of thumb", "B. Harmony, not conflict", "C. Unity of direction", "D. Discipline"}, 1));
        questions.add(new Question("In Six Sigma, the goal is to reduce defects to approximately:", 
            new String[]{"A. 34 per million opportunities", "B. 3.4 per million opportunities", "C. 0.34 per million opportunities", "D. 340 per million opportunities"}, 1));
        questions.add(new Question("Which creativity technique encourages generating many ideas without criticism?", 
            new String[]{"A. Brainstorming", "B. Morphological analysis", "C. Checklist method", "D. Reverse brainstorming"}, 0));
        questions.add(new Question("Which project management tool identifies the critical path of activities?", 
            new String[]{"A. PERT", "B. Gantt Chart", "C. CPM", "D. Kanban"}, 2));
        questions.add(new Question("Which of the following is NOT one of the 5S steps?", 
            new String[]{"A. Sort", "B. Standardize", "C. Sustain", "D. Schedule"}, 3));
        questions.add(new Question("ISO 9001 mainly focuses on:", 
            new String[]{"A. Environmental protection", "B. Quality management system", "C. Workplace safety", "D. Financial management"}, 1));
        questions.add(new Question("Which component of the 7P marketing mix refers to employees and service providers?", 
            new String[]{"A. Product", "B. Promotion", "C. People", "D. Process"}, 2));
        questions.add(new Question("In a supply chain, who are the final users of products or services?", 
            new String[]{"A. Suppliers", "B. Manufacturers", "C. Distributors", "D. Customers"}, 3));
        return questions;
    }

    public static List<Question> getSFTQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("1. What is Software Testing?", 
            new String[]{"a) Writing code for software", "b) Executing software to find defects and verify requirements", "c) Designing software architecture", "d) Installing software"}, 1));
        questions.add(new Question("2. Which testing checks individual components of software?", 
            new String[]{"a) Integration Testing", "b) Unit Testing", "c) System Testing", "d) Acceptance Testing"}, 1));
        questions.add(new Question("3. Which testing is performed by end users?", 
            new String[]{"a) Unit Testing", "b) Integration Testing", "c) Acceptance Testing", "d) Regression Testing"}, 2));
        questions.add(new Question("4. Which testing is done after combining modules?", 
            new String[]{"a) Unit Testing", "b) Integration Testing", "c) System Testing", "d) Static Testing"}, 1));
        questions.add(new Question("5. Which testing ensures that new code changes do not affect existing functionality?", 
            new String[]{"a) System Testing", "b) Regression Testing", "c) Smoke Testing", "d) Acceptance Testing"}, 1));
        questions.add(new Question("6. Which document describes the testing approach, resources, and schedule?", 
            new String[]{"a) Test Case", "b) Test Plan", "c) Bug Report", "d) Test Script"}, 1));
        questions.add(new Question("7. Which testing is performed without executing the code?", 
            new String[]{"a) Static Testing", "b) Dynamic Testing", "c) System Testing", "d) Performance Testing"}, 0));
        questions.add(new Question("8. What is a defect in software testing?", 
            new String[]{"a) A feature of the software", "b) An error in the program that causes incorrect results", "c) A testing technique", "d) A type of documentation"}, 1));
        questions.add(new Question("9. Which testing checks the complete and integrated software system?", 
            new String[]{"a) Unit Testing", "b) Integration Testing", "c) System Testing", "d) Regression Testing"}, 2));
        questions.add(new Question("10. What is the purpose of a test case?", 
            new String[]{"a) To develop software", "b) To execute and verify expected results of software", "c) To design the user interface", "d) To create documentation"}, 1));
        return questions;
    }

    public static List<Question> getMADQuestions() {
        List<Question> questions = new ArrayList<>();
        questions.add(new Question("1. What is Android?", 
            new String[]{"A. Programming language", "B. Mobile Operating System", "C. Web Browser", "D. Database"}, 1));
        questions.add(new Question("2. Which company developed Android?", 
            new String[]{"A. Microsoft", "B. Apple", "C. Google", "D. IBM"}, 2));
        questions.add(new Question("3. Which IDE is commonly used for Android application development?", 
            new String[]{"A. NetBeans", "B. Android Studio", "C. Visual Studio Code", "D. Eclipse IDE"}, 1));
        questions.add(new Question("4. What does JDK stand for?", 
            new String[]{"A. Java Development Kit", "B. Java Deployment Kernel", "C. Java Design Kit", "D. Java Data Kit"}, 0));
        questions.add(new Question("5. Which virtual machine was originally used in Android?", 
            new String[]{"A. JVM", "B. Dalvik Virtual Machine", "C. Python VM", "D. Node VM"}, 1));
        questions.add(new Question("6. What does AVD stand for in Android?", 
            new String[]{"A. Android Virtual Device", "B. Android Visual Display", "C. Application Virtual Device", "D. Android Variable Device"}, 0));
        questions.add(new Question("7. Which UI component is used to accept user text input?", 
            new String[]{"A. TextView", "B. Button", "C. EditText", "D. ImageView"}, 2));
        questions.add(new Question("8. Which Android component is used to perform background tasks?", 
            new String[]{"A. Activity", "B. Service", "C. Broadcast Receiver", "D. Content Provider"}, 1));
        questions.add(new Question("9. Which database is commonly used in Android applications?", 
            new String[]{"A. MySQL", "B. Oracle", "C. SQLite", "D. MongoDB"}, 2));
        questions.add(new Question("10. What is the final package format used to install Android applications?", 
            new String[]{"A. .exe", "B. .apk", "C. .jar", "D. .zip"}, 1));
        return questions;
    }
}