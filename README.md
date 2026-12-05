# Rebetonia Software

Rebetonia Software is a small system for submitting and managing performance requests for Rebetonia. It consists of an Android app and a PHP website backed by MySQL.

The version here is old and no longer connects to an active backend. InfinityFree hosting has been disabled and the Firebase project is pending deletion. Getting it running again would require new connection details, a new database and probably a new Firebase project.

## Repository

The repository has two main parts:

- `Rebetonia-Request-Manager` — Android app for viewing and managing requests.
- `Rebetonia-Website` — PHP/HTML/CSS website for submitting requests and managing them through the admin panel.

## Rebetonia-Request-Manager

An Android app written in Java. Its main job is to open the management page inside a WebView, with a few extra settings and push notifications.

### Features

- Displays the admin panel inside an Android WebView.
- Content refresh, fullscreen mode and zoom.
- Automatic or manual dark mode.
- Settings for colors, spacing, border weight, roundness and font weight.
- PT Mono Regular font.
- Push notifications through Firebase Cloud Messaging (FCM).
- Automatically subscribes the device to the FCM topic `band`.
- Checks for new versions through `check_version.php`.
- Translations for English, Greek and Italian.
- Unit tests for URL construction.

### Technologies

- Java
- Android SDK
- Gradle Kotlin DSL (`build.gradle.kts`)
- AndroidX / AppCompat
- Android WebView
- Firebase Cloud Messaging
- AmbilWarna color picker
- JUnit

### App workflow

When the app starts, it:

1. Subscribes to the FCM topic `band`.
2. Requests notification permission on Android 13 and newer.
3. Reads settings from `SharedPreferences`.
4. Builds the URL through `URLBuilder` and `URLManager`.
5. Loads the management page in the WebView.

`URLManager` currently points to the old address:

```text
https://rebetonia.rf.gd/admin-09fio23r09fJF093L.php
```

This address should not be considered active.

### Firebase configuration

The app used the file `Rebetonia-Request-Manager/app/google-services.json`, which was connected to the Firebase/Google Cloud project:

```text
request-manager-rebetonia
```

On December 4, 2026, the project was put into the deletion process. The old configuration is not enough for a new installation or deployment. A new Firebase project and a new `google-services.json` will be needed if push notifications are still required.

## Rebetonia-Website

The website is written in PHP, HTML and CSS. It is used to submit performance requests and manage them through the admin panel.

### Files

- `index.html` — homepage and social media links.
- `application_supplier.html` — form for suppliers/partners.
- `request.html` — performance request form.
- `success.html` — confirmation page after submission.
- `submit.php` — processes requests and saves them to MySQL.
- `admin-09fio23r09fJF093L.php` — admin panel.
- `notify.php` — sends push notifications through FCM.
- `check_version.php` — endpoint used by the Android app to check its version.
- `composer.json` / `composer.lock` — PHP dependencies.

### Request submission

The basic flow is:

1. The user enters their contact details, fee, duration and any additional information.
2. The form sends the data to `submit.php`.
3. The request is saved in the MySQL `Reqs` table.
4. A notification is sent through Firebase Cloud Messaging.
5. The user is redirected to `success.html`.

### Request management

The admin panel separates requests into:

- New
- Important
- Normal
- Trash

It also supports:

- Marking and unmarking a request as important.
- Moving requests to Trash.
- Restoring or permanently deleting requests.
- Manually clearing Trash.
- Automatically deleting requests that have been in Trash for more than 15 days.
- Night mode and formatting that can be configured from the Android app.

## Hosting and external services

### InfinityFree

The website was hosted at:

```text
http://rebetonia.rf.gd
```

The InfinityFree account was suspended/deactivated on request. The app and PHP scripts used this host for the website, API endpoints and MySQL database. The database is no longer available there.

### Firebase

Firebase was used for:

- Firebase Cloud Messaging.
- Subscribing Android devices to the `band` topic.
- Sending notifications when new requests were submitted.

The related Google Cloud project is pending permanent deletion.

## Local setup

These instructions are mostly for testing or archival purposes. They do not bring the old online services back by themselves.

### Website and MySQL

1. Install a local web server, such as XAMPP, Laragon or PHP CLI together with MySQL.
2. Put the contents of `Rebetonia-Website` in the server's hosting directory, for example `htdocs`.
3. Create a MySQL database and the `Reqs` table, using the fields required by `submit.php` and `admin-09fio23r09fJF093L.php`.
4. Update the database connection details in the PHP configuration files.
5. Install the PHP dependencies with Composer, if needed.

### Android app

1. Open Android Studio.
2. Select **Open an Existing Project** and open the `Rebetonia-Request-Manager` directory.
3. Wait for Gradle sync to finish.
4. If using a new Firebase project, put its `google-services.json` in the `app/` directory.
5. Change the URL in `URLManager` so it points to your backend.
6. Run the app on an emulator or Android device.

## Security

The repository is public and should be checked before being used again. Older versions of the code may contain, or may have contained:

- MySQL host, database name, username and password.
- Firebase project identifiers and API keys.
- Hosting credentials or other connection details.
- Social links, images and personal information.

`google-services.json` is not itself a password or private key. Still, API key restrictions and the enabled services should be checked. MySQL passwords, private keys and service-account files are actual secrets and should be revoked or changed if they have been published.

Before reusing the project:

1. Create new MySQL credentials.
2. Remove passwords and secrets from the PHP files. Use environment variables or server-side configuration instead.
3. Add proper authentication to the admin panel. The hard-to-guess filename `admin-09fio23r09fJF093L.php` is not security. It needs session-based authentication and proper password hashing.
4. Check input validation and use prepared statements (for example, PDO) for database queries. Forms should be protected against SQL injection and XSS.
5. Create a new Firebase project if needed and replace the related keys. Firebase App Check can also be added where it makes sense.
6. Check the entire Git history for old credentials. Removing them from the current branch is not enough.

If secrets were pushed to the Git history, they need to be revoked and the history needs to be cleaned, for example with `git filter-repo`, followed by a force push of the cleaned refs. Anyone with an old clone will need to update it or clone the repository again.

## Project status

- GitHub repository: public, mainly for portfolio purposes.
- InfinityFree hosting: suspended/deactivated on request.
- Firebase project: pending permanent deletion.
- MySQL database: no longer available through the old hosting account.
- Backend: not running on the old online infrastructure.

There is no guarantee that the project will run as-is without changes to its connections and services.

## License

No specific license has been defined in the repository. Having a public GitHub repository does not automatically grant permission to copy, use or redistribute the code. A license should be added if that is intended.

## Author

**Jason Tantaros**  
GitHub: [@iasonasTan](https://github.com/iasonasTan)
