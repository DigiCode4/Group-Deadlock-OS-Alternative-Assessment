# Group-Deadlock-OS-Alternative-Assessment
In partial fulfillment of the requirement for the course: ICS26012 – OPERATING SYSTEMS
Github Repository: https://github.com/DigiCode4/Group-Deadlock-OS-Alternative-Assessment
The JAR File can be located in: ICS26012\out\artifacts\ICS26012_jar

# CPU and Disk Scheduling Simulator: Group Deadlock : ICS26012 - Operating Systems

# About:
A Java program that simulates CPU scheduling and disk scheduling
algorithms. Every algorithm is accessible from one main menu (MainDashboard), and each
module is contributed by the following.

# Members - Modules - Roles:
- Leocadio IV R. Belaro        : Multilevel Queue (MLQ)  -  (Leader)
- Marquin Angelo Budomo        : Shortest Job First (SJF) - (Documentation Lead)
- Diesel Tau Cruz              : SCAN          -            (Testing Lead)
- Charles Kianne Militante     : LOOK          -           (Video Lead)

# Requirements:
- Java JDK Version 10 or 11 (and newer versions)
- A computer with a desktop screen (the program opens windows)
- No other libraries are needed (Swing and AWT come with the JDK) No database and no internet connection are required.


# File Structure:
All files are in the package ics26012, so they must be inside a folder named ics26012.
your-folder/ics26012/
    MainDashboard.java    Main menu and entry point of the program. Shows one button
                          per module under CPU Scheduling and Disk Scheduling, opens
                          the chosen module, and has the About and Exit buttons.
                          
    MultilevelQueue.java  CPU Scheduling - Multilevel Queue (MLQ).
    SJF.java              CPU Scheduling - Shortest Job First (SJF).
    ScanApp.java          Disk Scheduling - SCAN.
    LookModule.java       Disk Scheduling - LOOK.

# How the files connect:
- MainDashboard.java lists every module in its registerModules() method.
- Each module file has a small inner class named Module that follows the
  SchedulerModule interface, which is how MainDashboard shows it as a menu button.
- When a module's button is clicked, MainDashboard calls createPanel() and shows the
  module screen. The '<- Back to Main Menu' button on each screen returns to the menu.
- The modules do not depend on each other, but all of them depend on MainDashboard.java,
  and MainDashboard.java refers to all of them. So all five files must be compiled together.

# How to Run:
Option 1:
- Download from the repository or the gdrive Link(only provided to our professor)
- Unzip if needed.
- Run it by double clicking the Jar file “ICS26012.jar”

Option 2:
- Compile and run from the source code
- Check that the JDK is installed by typing “javac -version”. A version number should appear.
- Open Command Prompt, Windows PowerShell or Terminal.
  Go to the folder that contains the “ics26012” folder (for example, the src folder):
  “cd C:\Users\<name>\Documents\OS\ICS26012\src"
- Create the output folder:
  “mkdir out”
- Compile all the files.
  Windows (Command Prompt or PowerShell):
  “javac -encoding UTF-8 -d out *.java”
- Run the main menu:
  java -cp out ics26012.MainDashboard

MLQ has no stand-alone launcher. Open it from the main menu.

# Using IntelliJ IDEA instead:
- Open the folder that contains ics26012 as a project
- Right-click that folder -> Mark Directory as -> Sources Root
- Open MainDashboard.java and click the run arrow next to main

# How to Use:
- On the main menu, click a module under CPU Scheduling or Disk Scheduling
- Use the 'Back to Main Menu' button to return, 'About' to see the group details,
  and 'Exit' to close the program (it asks for confirmation)
- For the steps and outputs of each algorithm, see its own readme in a directory:
/Readme_Files/
	readme_mlq.txt       (Multilevel Queue)
	readme_sjf.txt       (Shortest Job First)
	readme_scan.txt      (SCAN)
	readme_look.txt      (LOOK)


