# Team 201 CS346 Project - WatSmart for UWaterloo Students

## Authors

Victor Yun (vyun), Kwan Yoon (k9yoon), Steven Chung (schungpi), Sally Hong (y88hong)

## Project Overview
"WatSmart" is a unified application designed to simplify University of Waterloo students' lives by combining features of multiple applications into one efficient platform. It will integrate key features including journaling, scheduling, and news updates from multiple apps to support academic and personal organization.

## Project Proposal

[Team 201 Project Proposal](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Project-Proposal)

## Installation Details

Our application includes a client (frontend) and a server (backend). Please follow the steps below to run our application:

### Run the server/backend

1. Ensure that Docker is running locally
2. Run `docker run -p 8080:8080 team201/team201-server:latest` (Docker Hub)
3. You should now see the server logs in your terminal.  Keep the Docker container running.

### Run the client/frontend

1. Download and run the installer from one of the following options:
- [team201-project-1.0.4.dmg (Mac)](https://git.uwaterloo.ca/y88hong/team201-project/-/blob/main/release/team201-project-1.0.4.dmg?ref_type=heads)
- [team201-project-1.0.4.msi (Windows)](https://git.uwaterloo.ca/y88hong/team201-project/-/blob/main/release/team201-project-1.0.4.msi)
2. Follow the instructions until the application is installed
3. Open the application and the login/registration page should be shown

### Software Releases

[Sprint 1 Release Note](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Sprint-1-Release-Note-(Version-1.0.0))

[Sprint 2 Release Note](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Sprint-2-Release-Note-(Version-1.0.1))

[Sprint 3 Release Note](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Sprint-3-Release-Note-(Version-1.0.2))

[Sprint 4 Release Note](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Sprint-4-Release-Note-(Version-1.0.3))

[Latest Release](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Latest-Release-(Version-1.0.4))

## Requirements

[Requirements](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Requirements)

## Architecture & Design
[Architecture & Design](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Architecture-&-Design)

## Reflection on Practices
[Discussion](https://git.uwaterloo.ca/y88hong/team201-project/-/wikis/Reflection-on-Practices)

## Meeting Minutes
[All meetings](https://git.uwaterloo.ca/y88hong/team201-project/-/tree/main/meeting-minutes?ref_type=heads)

## Notes
If Docker container disconnects while using the application, user-related notes and calendar tasks will disappear.  The application will not crash and dialogs will pop up indicating that the features cannot be used.  Once the server runs again (eg, starting Docker container), wait for the logs to say "listening to port 8080" (IMPORTANT) again, and the user's notes/tasks will reappear.
