# ATI LMS

Advanced Technological Institute Learning Management System - an Android app built for a university (HNDIT) assignment.

## Tech stack

- Language: Java
- UI: Android Views + XML layouts, Material Components, RecyclerView, BottomNavigationView, MaterialCardView
- Backend: Firebase Authentication + Cloud Firestore (NO Firebase Storage - free Spark plan only)
- Min SDK: API 27 (Android 8.1) - target device Samsung Galaxy A2 Core
- Package: com.ati.lms
- Design: Blue/gray palette, rounded cards, Light + Dark mode

## Files without Firebase Storage

Firebase **Storage is NOT used** because it requires the paid Blaze plan. Instead, notes, past
papers and assignment attachments are stored as **file URL links** (for example a public Google
Drive / OneDrive share link). Lecturers paste a link when creating a resource or assignment;
students tap Download/Open to launch it. This keeps the whole app on the free Spark plan.

## Roles

- Student - Home, Courses, Assignments
- Lecturer - Home, Management, Course

## Course structure

5 fixed courses: HNDIT, HNDM, HNDE, HNDTHM, HNDA.

Course -> Year (1st / 2nd) -> Semester (1 / 2) -> Module -> (Notes / Past Papers / Quizzes)

## Build (Android Studio)

1. Open the project folder in Android Studio and let Gradle sync.
2. This project uses Android Gradle Plugin 8.1.4 with Gradle 8.2, resolved from the
   google() repository configured in settings.gradle (pluginManagement).

## Firebase setup (required before running)

1. Create a Firebase project at https://console.firebase.google.com.
2. Add an Android app with package name com.ati.lms.
3. Download google-services.json and place it in the app/ folder (see google-services.json.EXAMPLE).
4. In the Firebase console enable ONLY:
   - Authentication -> Email/Password sign-in.
   - Cloud Firestore (start in test mode for the assignment, or use the rules below).
   - Do NOT enable Storage (not needed, and it requires billing).

### Suggested Firestore rules (assignment level, not production)

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Firestore collections

- users - uid, name, email, role (STUDENT/LECTURER), enrolledCourse/Year/Semester, position, photoUrl
- courses - the 5 fixed courses
- modules - courseCode, year, semester, title
- notes, pastPapers - moduleId, title, fileUrl (link), fileType
- quizzes -> questions (subcollection) - MCQ with correctIndex
- quizAttempts - uid, quizId, score, total, timestamp
- notices - title, body, postedBy, timestamp
- assignments - title, course, year, semester, module, description, dueDate, uploadedDate, lecturerName, attachmentUrl (link), attachmentName

## Seeding the 5 courses (one-time)

The Courses tab is empty until Firestore has the courses. Temporarily add this line to
`LoginActivity.onCreate(...)`, run the app once, then remove it:

```java
com.ati.lms.data.CourseSeeder.seedIfEmpty();
```

## Creating accounts

On the Register screen choose Student or Lecturer. Students pick their enrolled course/year/semester.
Register a Lecturer to add modules/notices/quizzes/assignments, and a Student to view them.