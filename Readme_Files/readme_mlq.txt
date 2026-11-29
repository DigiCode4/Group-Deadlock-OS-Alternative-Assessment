Multilevel Queue (MLQ) CPU Scheduling : Leocadio IV R. Belaro : 3-ITH

Requirements:
Java JDK Version 10 or 11 (newer versions also work)

Installation Process:
- Download MultilevelQueue.java and MainDashboard.java from the repository
  (MLQ opens from the main menu, so it needs MainDashboard.java and the other
  module files: SJF.java, ScanApp.java and LookModule.java)
- Put all five files inside a folder named ics26012
- Move the ics26012 folder to a suitable and accessible place / folder for ease of access
- (Optional: Open the Java File on any IDE to see source code + credentials)

How to Run:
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

How to Use:
1. Configuration (Top of the Screen)
- Enter the Number of processes (1 to 10)
- Enter the Number of queues (2 to 3). Queue 1 is the highest priority
- Choose the algorithm of each queue: FCFS, SJF, Priority or Round Robin
- Enter the Time quantum (ms) of every queue that uses Round Robin (at least 1)
2. Processes Table (Middle of the Screen)
- Double-click a white cell to type: Process ID, Queue, Arrival Time, Burst Time
  and Priority (Priority is only needed by processes in a Priority queue)
- Grey cells are filled in by the program
- Process IDs must be unique, Arrival Time must be at least 0, Burst Time at least 1,
  and every value at most 9,999
3. Click 'Run Simulation' to run the program and solve the problem
   (Click 'Reset / Clear' to start over)
- Invalid input shows an error message instead of running

After clicking Run Simulation, it will output the following:

Processes Table (Grey Columns):
1. Completion Time per Process
2. Turn Around Time per Process
3. Waiting Time per Process
4. Response Time per Process

Averages Section:
5. Average Completion Time
6. Average Turn Around Time
7. Average Waiting Time
8. Average Response Time
9. CPU Utilization
10. Throughput

Bottom of the Screen:
11. Gantt Chart (idle time is shown in gray, each block shows its process and queue)

Note: MLQ is run from the main menu. It does not have its own stand-alone launcher.
