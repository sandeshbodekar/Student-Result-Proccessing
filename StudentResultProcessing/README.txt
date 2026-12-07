STUDENT RESULT PROCESSING WITH GUI - JAVA MINI PROJECT

REQUIREMENTS
- Java JDK 8 or later
- Windows, macOS, or Linux

FILES
- StudentResultProcessing.java : Complete Java Swing application
- README.txt                   : Project instructions

FEATURES
1. Enter student name, roll number, and marks for five subjects.
2. Validate marks (whole numbers from 0 to 100).
3. Calculate total marks, percentage, grade, CGPA, and class rank.
4. Save student records in students.csv.
5. Save an individual report card in reportcards/<roll>_report.txt.
6. Saving a roll number that already exists updates that student's record.
7. Rank is calculated among all students currently saved in students.csv.
   Students with equal totals receive the same rank.

GRADE RULES
- 90-100% : A+
- 80-89%  : A
- 70-79%  : B
- 60-69%  : C
- 50-59%  : D
- 40-49%  : E
- Below 40%: F

CGPA
This mini-project uses a simple 10-point conversion:
CGPA = Percentage / 10.
Actual institutions may use a different official CGPA conversion formula.

HOW TO COMPILE AND RUN
1. Extract the ZIP file.
2. Open a terminal or command prompt in the extracted folder.
3. Compile:
       javac StudentResultProcessing.java
4. Run:
       java StudentResultProcessing

DATA FILES
The application creates students.csv and a reportcards folder in the
same working directory when you save a report. Keep these files to retain
the saved student records between application runs.
