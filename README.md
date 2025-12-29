FitLife - Workout & Progress Tracker
FitLife is an Android application designed to help users track their fitness journey. It allows users to log workouts, monitor weekly activity via visual charts, and see their overall progress percentage.

🚀 Features
Dashboard: View overall workout completion percentage.

Progress Tracking: Visualized weekly activity chart.

Workout Logs: Track total, completed, and pending workouts.

Recent Activity: Quickly see details of your last recorded session.

🛠️ Prerequisites
Before you begin, ensure you have the following installed:

Android Studio (Ladybug or newer recommended)

Android SDK Platform (API 31 or higher)

JDK 17 (or the version bundled with Android Studio)

Git (for cloning the repository)

📥 Getting Started
1. Clone the Repository
Open your terminal or command prompt and run:

Bash

git clone https://github.com/your-username/FitLife.git
2. Open in Android Studio
Launch Android Studio.

Select Open (or File > Open).

Navigate to the folder where you cloned the project and select the root folder (the one containing build.gradle).

Wait for the Gradle Sync to finish. This may take a few minutes as it downloads dependencies.

3. Set Up Permissions (Android 13+)
This project is configured to handle modern Android storage permissions. If you are running on an emulator or device with Android 13 or 14, ensure you accept the "Media Access" prompt to allow the app to function correctly.

🏗️ Project Structure
ui/fragments/: Contains ProgressFragment.java for the dashboard logic.

viewmodel/: Handles data logic and communication with the UI.

res/layout/: Contains fragment_progress.xml and item_stat_small.xml for the UI design.

utils/: Helper classes like SessionManager for user state.

🖥️ Running the App
Connect a physical device or start an Android Emulator.

Click the Run button (green play icon) in the top toolbar of Android Studio.

Select your device and click OK.

🛠️ Built With
Java - Primary programming language.

ViewModel & LiveData - For reactive UI updates.

Material Design - For modern UI components and cards.

XML - For UI layouts.
