# Group-Deadlock-OS-Alternative-Assessment
In partial fulfillment of the requirement for the course: ICS26012 – OPERATING SYSTEMS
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
Java JDK Version 10 or 11 (and newer versions)
A computer with a desktop screen (the program opens windows)
No other libraries are needed (Swing and AWT come with the JDK)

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
- Open Command Prompt / Terminal / Windows Powershell
- Navigate to the folder containing the ics26012 folder
	ex: cd samplefolder
- Compile all files using javac
	ex: javac -d out ics26012/*.java
	(Windows Command Prompt: javac -d out ics26012\*.java)
- Run the main menu using java
	ex: java -cp out ics26012.MainDashboard

# Running a single module (for testing):
	java -cp out ics26012.SJF
	java -cp out ics26012.ScanApp
	java -cp out ics26012.LookModule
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


