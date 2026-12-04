# How to upload this project to GitHub and get the APK  
*(Complete beginner guide)*

Follow these steps carefully one by one.

---

## Part 1 – Create a GitHub account (skip if you already have one)

1. Go to [https://github.com](https://github.com)
2. Click **Sign up**
3. Enter your email, create a password, and choose a username
4. Verify your email if asked

---

## Part 2 – Create a Private repository

1. After logging in, click the **+** icon in the top-right corner
2. Click **New repository**
3. Fill in the form:
   - **Repository name**: `GymSupps` (or any name you like)
   - **Description**: `My private workout and supplements tracker`
   - Select **Private** (important – this keeps it only visible to you)
   - **Do NOT** check “Add a README file”
   - **Do NOT** add .gitignore or license
4. Click the green **Create repository** button

---

## Part 3 – Upload the project files

You now see an empty repository page. We will upload the files.

### Easiest method (using the website):

1. On the new repository page, click **uploading an existing file** (or the link that says “uploading an existing file”)
2. Open the `GymSupps` folder on your computer
3. Select **ALL** files and folders inside it:
   - `.github` folder
   - `app` folder
   - `gradle` folder (if present)
   - `build.gradle.kts`
   - `settings.gradle.kts`
   - `gradle.properties`
   - `README.md`
   - `GITHUB_INSTRUCTIONS.md`
   - `.gitignore`
4. Drag them into the browser upload area **or** click “choose your files”
5. At the bottom, write a short message like: `Initial upload of Gym & Supps`
6. Click the green **Commit changes** button

Wait until the upload finishes (it may take 20–60 seconds).

---

## Part 4 – Build the APK with GitHub Actions

1. At the top of your repository page, click the **Actions** tab
2. You should see a workflow called **Build APK**
3. Click on **Build APK**
4. Click the **Run workflow** button (on the right)
5. Click the green **Run workflow** button that appears
6. Wait 3–6 minutes. You will see a yellow circle → then a green checkmark when it finishes

---

## Part 5 – Download your APK

1. After the workflow shows a green checkmark, click on the completed run (the one that says “Build APK”)
2. Scroll down to the **Artifacts** section
3. You will see a file called **GymSupps-APK**
4. Click it to download a ZIP file
5. Open the ZIP – inside you will find the `.apk` file
6. Transfer that APK to your Android phone and install it  
   (You may need to allow “Install from unknown sources” in your phone settings)

---

## Future updates

Whenever you want a new version of the app:

1. Make changes to the code (or ask me to make changes)
2. Upload the new/changed files to GitHub the same way
3. Go to **Actions** → **Run workflow** again
4. Download the new APK

---

## Need help?

If any step fails, take a screenshot of the error and send it to me. I’ll help you fix it.
