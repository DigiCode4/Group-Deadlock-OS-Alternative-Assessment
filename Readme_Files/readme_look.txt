LOOK Disk Scheduling : Charles Kianne Militante : 3-ITH

Requirements:
Java JDK Version 10 or 11 (newer versions also work)

Installation Process:
- Download LookModule.java and MainDashboard.java from the repository
  (LOOK opens from the main menu, so it needs MainDashboard.java and the other
  module files: MultilevelQueue.java, SJF.java and ScanApp.java)
- Put all five files inside a folder named ics26012
- Move the ics26012 folder to a suitable and accessible place / folder for ease of access
- (Optional: Open the Java File on any IDE to see source code + credentials)

How to Run:
- Open Command Prompt / Terminal / Windows Powershell
- Navigate to the folder containing the ics26012 folder
	ex: cd samplefolder
- Compile the program using javac
	ex: javac -d out ics26012/*.java
- After compilation, run the program using java
	ex: java -cp out ics26012.MainDashboard
- On the main menu, click 'LOOK' under Disk Scheduling
- (To open only the LOOK screen, run:  java -cp out ics26012.LookModule)

How to Use:
- Input Initial Head Position, Initial Direction (toward higher or lower cylinders),
  Disk Size (default 200), Seek Rate (default 4 ms/cylinder) and Request Queue
  (separate the requests with spaces or commas, up to 50 requests)
- Click 'Load Sample Data' to fill in an example, or 'Reset / Clear' to empty the inputs
- Click 'Compute' to run the program and solve the problem
- (Optional: tick 'Ask "Input again (Y/N)?" after each run' to be asked after every
  computation whether to enter new data)
- After clicking Compute, it will output the following:

Left Side of the Screen (Top):
1. Seek Sequence Table (Step, From, To, Head Movement, Cumulative)

Left Side of the Screen (Bottom, Summary):
2. Seek Sequence
3. Total Head Movement
4. Average Seek Distance
5. Seek Time

Right Side of the Screen:
6. Graph of the Head's Path
