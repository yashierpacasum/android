SimpleAttendance - Android Studio (Java) + Firebase Firestore
Features: Add, Edit, Update, Delete attendance records.

1. Android Studio > File > Open > select the SimpleAttendance folder. Let Gradle sync.
   (If asked to upgrade the Android Gradle Plugin, accept.)
2. Firebase Console: create project > Add Android app, package name: com.example.simpleattendance
3. Download google-services.json and REPLACE SimpleAttendance/app/google-services.json
4. Firebase Console > Firestore Database > Create database (test mode).
5. Run the app.

Note: gradlew / gradle-wrapper.jar are not included; Android Studio uses gradle/wrapper/gradle-wrapper.properties
(Gradle 8.7) to download Gradle automatically on first sync.
