# Competitive Programming Coach
A Java desktop application that helps Codeforces users track their progress, analyze their performance, and explore the Codeforces problemset.
## The Problem
Competitive programmers often solve hundreds or even thousands of problems, making it difficult to keep track of their progress and identify areas where they need improvement. Codeforces provides submission history and problem statistics, but users may have to navigate different pages and analyze this information themselves.
I built this project to bring problem exploration, performance tracking, and statistical analysis together in one application, helping competitive programmers better understand their progress.
## Features
- Downloads a user's submission history and the Codeforces problemset through the API
- Calculates the solve rate for each topic tag (dp, graphs, greedy, ...)
- Shows the weakest topics in a bar chart
- Recommends unsolved problems that match the user's weak topics and are slightly above
  their current rating
- Opens a recommended problem on Codeforces with a double click
- Saves downloaded data locally, so repeat runs are fast

## How It Works
The application connects to the Codeforces API to retrieve a user's submission history and
the full problemset. It parses the JSON data with Gson, stores it locally as JSON files,
and calculates statistics per topic. A recommender then picks unsolved problems for the
user's weakest topics. Everything is shown in a JavaFX interface.
![System diagram](CPC%20Diagram.png)
## Tech Stack
Language: Java
Libraries:
- JavaFX - graphical user interface.
- Gson - JSON parsing and serialization.
External Tools:
- Codeforces API - retrieving submission history and problemset data.
- Git and GitHub - version control.
- Maven - project management tool
- Local Storage: JSON files.
## Setup
1. Install Java 21 or newer.
2. Go to the Releases page and download the latest `.jar` file.
3. Run it: `java -jar competitive-programming-coach-1.0-SNAPSHOT.jar`

Runs on Apple Silicon Macs, and should run on Windows and Linux (included in the build
but not tested). Intel Macs are not supported by this build.
## Usage
1. Launch the application.
2. Enter your Codeforces handle and click **Analyze**. The first run takes about
   10 seconds because it downloads the problemset.
3. Look at the weakest-topics chart.
4. Browse the recommended problems and double-click one to open it on Codeforces.
5. Tick **Re-download data** if you want fresh data after solving new problems.
## Future Plans
Features planned beyond the initial MVP:
- Additional Platforms: Support other competitive programming platforms, such as AtCoder and CodeChef.
- Improved Visualizations: Introduce additional charts and performance metrics.
- Advanced Progress Tracking: Provide more detailed long-term progress dashboard.
- Track problems solved by difficulty and topic.
- Analyze their submission history and view performance statistics.

