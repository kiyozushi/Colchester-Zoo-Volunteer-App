# Staff & Volunteer Chat · Android prototype

> **Independent student project**  
> This is an unofficial portfolio project. It is not affiliated with, commissioned by or endorsed by Colchester Zoo. The zoo’s name identifies the setting for the exercise. This app is not an official communication channel.

![Android API 24+](https://img.shields.io/badge/Android-API%2024%2B-173D35?style=flat-square&logo=android&logoColor=9DE0B0)
![Java 11](https://img.shields.io/badge/Java-11-243248?style=flat-square)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-553B16?style=flat-square&logo=firebase&logoColor=FFCA55)

I built the Android front end around a simple question. How could a volunteer catch up on announcements and ask a member of staff a question without getting lost in a group chat?

The prototype gives staff and volunteers separate dashboards. Staff can post an announcement, volunteers can read it on their dashboard, and either group can start a one-to-one conversation or join the group chat.

## Explore the code

| Feature | How it works |
| --- | --- |
| [Sign-in](./app/src/main/java/com/example/colchesterzoo/authdemo/MainActivity.java) | Firebase Authentication handles email and password sign-in. The app reads the user's role from Firestore to choose a dashboard. |
| [Staff broadcasts](./app/src/main/java/com/example/colchesterzoo/authdemo/BroadcastActivity.java) | Staff write announcements that appear on the [volunteer dashboard](./app/src/main/java/com/example/colchesterzoo/authdemo/VolunteerDashboardActivity.java). |
| [Contact list](./app/src/main/java/com/example/colchesterzoo/authdemo/ContactListActivity.java) | Users can find a contact by name and role and open a [one-to-one chat](./app/src/main/java/com/example/colchesterzoo/authdemo/PrivateChatActivity.java). |
| [Group chat](./app/src/main/java/com/example/colchesterzoo/authdemo/GroupChatActivity.java) | A Firestore listener updates the conversation as messages arrive. |

## Run a local demo

Use a separate Firebase project and fictional accounts. Please keep real staff and volunteer data out of the demo.

1. Open the repository in Android Studio and install Android SDK Platform 36.
2. Register an Android app in your Firebase project with the application ID `com.example.colchesterzoo.authdemo`.
3. Save your Firebase configuration as `app/google-services.json`. Git ignores this file.
4. Enable email/password sign-in and create a Cloud Firestore database. Configure access rules for your test accounts.
5. Create two test users in Firebase Authentication. In Firestore, add a document for each account at `users/{uid}`, using its Authentication UID as the document ID. Give each document a `name` and a lowercase `role` of `staff` or `volunteer`.
6. Sync Gradle and run the app on an emulator or device with Android API 24 or later.

**Try it out** — Sign in as staff and post a fictional shift update. Sign in as a volunteer to check the announcement, then open the contact list to reply directly.

---

Built by [Bobby Perfect](https://github.com/kiyozushi) · [Portfolio](https://kiyozushi.github.io/)
