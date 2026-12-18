# How to work on the BIOCORE robot code

## 1. One-time setup

1. Make a free GitHub account at https://github.com/signup and send your username to a mentor so they can add you to the repo.
2. Accept the invite email from GitHub (or open https://github.com/notifications).
3. Install **WPILib 2027** from https://github.com/wpilibsuite/allwpilib/releases. It includes WPILib VS Code, Java, and Gradle.
4. Install **Git** from https://git-scm.com/downloads (Windows: keep the default options). Then set your name once in a terminal:

   ```
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```

5. Install **REV Hardware Client 2** if you will configure motor controllers.

## 2. Clone the repo

In WPILib VS Code: press `Ctrl+Shift+P`, choose **Git: Clone**, paste the repo URL, and pick a folder. Sign in to GitHub when asked.

Or in a terminal:

```
git clone https://github.com/teamwaffleshawaii/FRC-9012-BIOCORE.git
cd FRC-9012-BIOCORE
```

Then build once (this downloads libraries, so do it with internet access):

```
./gradlew build
```

On Windows Command Prompt use `gradlew build`.

## 3. Every time you work

1. **Get the latest code:** `git checkout main` then `git pull`
2. **Make a branch for your change:** `git checkout -b your-name/what-you-are-doing`
   (for example `kai/intake-subsystem`)
3. **Edit, build, test.** Run `./gradlew build` before you commit. Never commit code that does not build.
4. **Commit small steps with clear messages:**

   ```
   git add .
   git commit -m "Add intake subsystem with one motor"
   ```

5. **Push your branch:** `git push -u origin your-name/what-you-are-doing`
6. **Open a pull request** on GitHub into `main`. A mentor or lead programmer reviews and merges it.

In VS Code you can do steps 2 to 5 from the Source Control panel (the branch icon on the left).

## Rules

- Do not push straight to `main`. Use a branch and a pull request.
- Pull before you start, and pull again before you open your pull request.
- Only the person driving the robot deploys, and they deploy from an up-to-date branch.
- If you get a merge conflict and are unsure, ask before forcing anything. Never use `git push --force` on `main`.

## Deploying to the robot

Connect to the robot, then in VS Code press `Shift+F5` or run **WPILib: Deploy Robot Code**. The team number (9012) is already set in `.wpilib/wpilib_preferences.json`.
