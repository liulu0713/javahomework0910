# Manual

This folder could contain information and screenshot on how to use the program.  If following this, we will get
an idea of what elements you have in the GUI, and to fully use it. Feel free to add additional files and link them. 

# BGArena Planner — User Manual

## Table of Contents

1. [Introduction](#1-introduction)
2. [System Requirements](#2-system-requirements)
3. [Launching the Application](#3-launching-the-application)
4. [GUI Overview](#4-gui-overview)
5. [Filtering Games](#5-filtering-games)
6. [Sorting Results](#6-sorting-results)
7. [Managing My List](#7-managing-my-list)
8. [Console Mode](#8-console-mode)
9. [Saving Your List](#9-saving-your-list)
10. [Troubleshooting](#10-troubleshooting)

---

## 1. Introduction

BGArena Planner helps you browse a large board game collection, narrow it down using flexible
filters, and build a personal shortlist of games you want to play. The application loads its data
from a bundled CSV file and requires no internet connection.

---

## 2. System Requirements

| Requirement | Minimum |
|-------------|---------|
| Java Runtime | Java 17 or later |
| Operating System | Windows 10, macOS 12, or Ubuntu 20.04 (any desktop with Java) |
| RAM | 256 MB free |
| Disk | 50 MB |

---

## 3. Launching the Application

### GUI Mode (recommended)

Run the main class `student.BGArenaGui`. If you are using the provided JAR:

```
java -jar bgarena-planner.jar
```

The window opens at 1 000 × 700 pixels and is centred on your screen. The full collection is
loaded automatically and displayed in the results table sorted by name.

### Console Mode

Run the main class `student.ConsoleApp`:

```
java -cp bgarena-planner.jar student.ConsoleApp
```

Type `help` at the prompt for a list of commands.

---

## 4. GUI Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│  Filter: [Column ▼] [Operator ▼] [Value          ]  [Asc] [Desc]       │
│                                                     [Apply]  [Reset]    │
├──────────────────────────────────────┬──────────────────────────────────┤
│                                      │                                  │
│          Results Table               │          My List                 │
│  # │ Name │ Rating │ Diff │ Rank … │  │  (game names in alpha order)    │
│  … │  …   │   …    │  …   │  …    │  │                                  │
│                                      │                                  │
├──────────────────────────────────────┴──────────────────────────────────┤
│  Add: [          ] [Add]   Remove: [          ] [Remove]   [Clear]      │
│  Status: Ready                                                           │
└─────────────────────────────────────────────────────────────────────────┘
```

| Area | Purpose |
|------|---------|
| **Filter bar** (top) | Build and apply a filter expression |
| **Results Table** (centre-left) | Displays matching games from the collection |
| **My List** (centre-right) | Your curated list of games to play |
| **Add / Remove / Clear** (bottom) | Manage the contents of My List |
| **Status bar** (very bottom) | Feedback on the last action |

---

## 5. Filtering Games

### Building a Filter

1. In the **Column** drop-down (labelled "Filter:"), choose the attribute you want to filter on
   (e.g. *Rating*, *Min Players*).
2. In the **Operator** drop-down, choose a comparison:

   | Operator | Meaning |
      |----------|---------|
   | `>`  | Greater than |
   | `<`  | Less than |
   | `>=` | Greater than or equal |
   | `<=` | Less than or equal |
   | `==` | Equal to |
   | `!=` | Not equal to |
   | `~=` | Name contains text (strings only) |

3. Type the comparison value in the text field to the right of the operator.
4. Click **Apply** (or press **Enter**).

**Example:** To find games rated 8 or above, choose *Rating* → `>=` → `8`, then click Apply.

### Progressive Filtering

Filters are **additive**. Each Apply narrows the current result further. For example:

1. Apply `Min Players >= 3` → 400 games remain.
2. Apply `Rating >= 7.5` → 120 games remain (from the 400 above).

To start over, click **Reset**.

### Filtering on Game Name

Use the `~=` operator with the *Name* column to search by partial name (case-insensitive).

- `name ~= catan` returns *Catan*, *Catan: Seafarers*, etc.
- `name == pandemic` returns only the exact title *Pandemic*.

### Resetting Filters

Click **Reset** at any time to clear all active filters and display the full collection.

---

## 6. Sorting Results

- Use the **Column** drop-down to choose which attribute to sort on.
- Click **Asc** for ascending order (A → Z, lowest → highest).
- Click **Desc** for descending order (Z → A, highest → lowest).
- Click **Apply** to refresh the table with the new sort.

When two games have the same value in the sort column, they are secondarily sorted by **Name**
ascending to ensure a stable, predictable order.

---

## 7. Managing My List

My List is your personal shortlist of games. It appears on the right side of the window and is
always displayed in alphabetical order.

### Adding Games

Type into the **Add** field and click **Add** (or press Enter):

| Input | What it does |
|-------|-------------|
| A number, e.g. `3` | Adds game #3 from the current results table |
| A range, e.g. `1-5` | Adds games #1 through #5 from the results table |
| A game name, e.g. `Catan` | Adds the game with that exact name (case-insensitive) |
| `all` | Adds every game currently shown in the results table |

**Double-click shortcut:** Double-click any row in the results table to add that game instantly.

Duplicates are silently ignored — a game already in the list will not be added a second time.

### Removing Games

Type into the **Remove** field and click **Remove**:

| Input | What it does |
|-------|-------------|
| A number, e.g. `2` | Removes game #2 from My List (by its position in the list) |
| A range, e.g. `1-3` | Removes games #1 through #3 from My List |
| A game name | Removes the named game |
| `all` | Equivalent to clicking **Clear** |

### Clearing the Entire List

Click **Clear** to remove all games from My List in one step.

---

## 8. Console Mode

Start the console application and type commands at the `>` prompt.

### Main Commands

| Command | Description |
|---------|-------------|
| `filter <expression>` | Apply a filter to the collection |
| `filter clear` | Remove all active filters |
| `list` | Show My List |
| `list add <input>` | Add a game / range / "all" to My List |
| `list remove <input>` | Remove from My List |
| `list clear` | Clear My List |
| `list save <filename>` | Save My List to a file |
| `help` | Show general help |
| `help filter` | Show filter syntax help |
| `help list` | Show list command help |
| `exit` | Quit the application |

### Console Filter Syntax

```
filter minPlayers>3
filter rating>=8,maxTime<=120
filter name~=pandemic --sort rating --desc
```

Append `--sort <column>` to sort on a column other than name.  
Append `--asc` or `--desc` to control direction.

---

## 9. Saving Your List

In GUI mode there is no Save button in the current release; saving is available through
**Console Mode**:

```
list save my_games.txt
```

The file will contain one game name per line in alphabetical order and will be written to the
working directory. If the file already exists it will be overwritten.

---

## 10. Troubleshooting

**The window does not open**  
Ensure Java 17 or later is installed: `java -version`. If an older version is reported, download
and install a current JDK.

**No games appear in the table**  
The bundled `collection.csv` resource may be missing from the JAR. Rebuild the project with
`mvn clean package` to ensure resources are packaged correctly.

**"Invalid filter" error dialog**  
Check that your value is valid for the selected column. Numeric columns (`rating`, `rank`, etc.)
do not support the `~=` (contains) operator. String search is only available for the `name`
column.

**Filter returns no results**  
Your progressive filters may be too restrictive. Click **Reset** to start fresh and apply a
looser filter.

**Index out of range when adding to My List**  
The number you entered is larger than the number of games currently shown in the results table.
Check the results count in the status bar and use a valid index.

**Double-click does not add the game**  
The game is already in My List. Duplicates are not added, and the status bar will say so.

---

*End of Manual*