SCAN Disk Scheduling : Diesel Tau V. Cruz : 3-ITH

Requirements:
Java JDK Version 10 or 11

Installation Process:
- Download ScanApp.java from the repository
- Put it inside a folder named Finals
- Move the Finals folder to a suitable and accessible place / folder for ease of access
- (Optional: Open the Java File on any IDE to see source code + credentials)

How to Run:
- Open Command Prompt / Terminal / Windows Powershell
- Navigate to the folder containing the Finals folder
	ex: cd samplefolder
- Compile the program using javac
	ex: javac Finals/ScanApp.java
- After compilation, run the program using java
	ex: java Finals.ScanApp

How to Use:
- Input Initial Head Position, Disk Size, Direction, Seek Rate and Request Queue
  (separate the requests with spaces or commas)
- Click 'Compute' to run the program and solve the problem
- After clicking Compute, it will output the following:

Left Side of the Screen (Top):
1. Seek Sequence Table (Step, From, To, Head Movement, Cumulative)

Left Side of the Screen (Bottom):
2. Seek Sequence
3. Edge Reached
4. Total Head Movement
5. Average Seek Distance
6. Seek Time
7. Calculation

Right Side of the Screen:
8. Graph of the Head's Path
