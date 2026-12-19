<img width="130" height="130" alt="uet" src="https://github.com/user-attachments/assets/3e1d49eb-7971-4ed6-9166-20e8e1a64791" />

# 2026-S-CYS-12

| Semester | Period | Courses |
|----------|--------|---------|
| Semester 1 | Feb – Jun 2026 | CMPE-111L AICT, CMPE-112L PFDS |
| Semester 2 | Sep 2026 – Jan 2027 | CMPE-211L OOP, CMPE-332L DBS |

---

## Repository layout

```
2026-S-CYS-12/
├── CMPE-111L AICT/               Labs 1–15 (.pdf, .py)
├── CMPE-112L PFDS/
│   ├── labwork/                  Weekly Python programs
│   ├── reports/                  Lab reports (.pdf)
│   ├── cea/                      ECAT engine
│   └── sem_project/              SignBridge (has its own README)
├── CMPE-211L OOP Lab_01 … Lab_12 Java lab programs (no Lab_08 folder)
├── CMPE-211L OOP Lab_Reports/    Lab reports (.pdf)
├── CMPE-211L OOP Java_Tasks/     50 practice tasks
├── CMPE-211L OOP Final_Project/  cosmos
├── CMPE-211L OOP CEP/            Pacman game and report
└── CMPE-332L DBS/                SQL, C# and reports
```

---
## Semester 1

### CMPE-111L – Applications of Information and Communication Technology 

- **Labs 1–7 (Snap):** lab reports as `.pdf`
- **Labs 8–13 (Python):** lab tasks as `.py`
- **Lab 14 (assignment) and Lab 15 (semester project):** `.py` and `.pdf`

Folder: `CMPE-111L AICT`

### CMPE-112L – Programming Fundamentals and Data Science

- **Labwork (Python):** weeks 1–4, 7, 9–13, 15–16 as `.py` (in `labwork/`)
- **Lab reports:** labs 1–8 and 10–15 as `.pdf` (in `reports/`)
- **CEA:** ECAT engine as `.py` with a `.pdf` guide (in `cea/`)
- **Semester project:** **SignBridge**, a gamified ASL learning app built with PyQt5 and TensorFlow (in `sem_project/`). See its own [README](CMPE-112L%20PFDS/sem_project/README.md) for setup, screens and tests.

 Folder: `CMPE-112L PFDS`

---

## Semester 2

### CMPE-211L – Object Oriented Programming 

- **Labs 1–7:** `.java` files, one folder per lab (`CMPE-211L OOP Lab_01` to `CMPE-211L OOP Lab_07`)
- **Labs 9-12** `.java` files, one folder per lab (`CMPE-211L OOP Lab_09` to `CMPE-211L OOP Lab_12`)
report `CEP_Report.pdf
- **Java tasks:** 50 practice tasks (`CMPE-211L OOP Java_Tasks`)
- **Lab reports:** labs 4–7 and the Java tasks as `.pdf` (`CMPE-211L OOP Lab_Reports`)
- **CEP:** complete pacman game `CMPE-211L OOP CEP` as .java with the 
- **Final Project**: cosmos:a sky observer"s log book and astro club app
`


### CMPE-332L – Database Systems 

- **Labs 1–3:** ERD diagram, SQL scripts, C# programs, and `.pdf` reports
- **Labs 4–6:** SQL queries (`.txt`) and `.pdf` reports
- **Labs 7:** C# Program, Windows Report Designer, and SQL Scripts.
- **Lab 8-10:** SQL queries (`.txt`) and `.pdf` reports
- **Northwind_Setup:** `northwind.sql` and northwind_data.sql`
Folder: `CMPE-332L DBS`

---

## How to run

| Work | How to run |
|------|------------|
| Python programs | `python "CMPE-112L PFDS/labwork/Week_01.py"` |
| SignBridge | `cd "CMPE-112L PFDS/sem_project"`, then `pip install -r requirements.txt`, then `python main.py` |
| Java programs | Open the lab folder in an IDE such as IntelliJ IDEA, or from the folder run `javac File.java` then `java ClassName` |
| Pacman (CEP) | `cd "CMPE-211L OOP CEP"`, then `javac PacmanGame.java`, then `java PacmanGame`. Move with W, A, S, D and press Q to quit |
| SQL files | Import `CMPE-332L DBS/Northwind.sql` into MySQL first, then run the lab `.txt` files in MySQL Workbench |
| C# programs | Open the project in Visual Studio. Set your own MySQL password in `DatabaseHelper.cs` (it is left as a placeholder) |

## Tools

- Python 3.10 or newer
- JDK 17 or newer
- Maven
- MySQL 8 and MySQL Workbench
- Visual Studio (C# labs)

---

## Author

- **Anaya Azam, 2026-S-CYS-12**
