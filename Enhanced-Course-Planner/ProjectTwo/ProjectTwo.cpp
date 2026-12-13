// Name: Project Two
// Author: Ian Leary
// Version: 1.0
// Description: ABCU Advising Course Catalog
//

//include neccessary libraries
#include <stdlib.h>
#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <algorithm>
#include <unordered_map>
#include <unordered_set>

using namespace std;

//Initialize  objects and variables
struct Course {
	string courseNumber;
	string courseName;
	vector <string> coursePreReqs;
};

vector<Course> courses;

// Course prerequisite dependency graph
unordered_map<string, vector<string>> courseGraph;

//Load data structure

void LoadDataStructure() {

	//Define file variable
	string fileName;

	//Get the correct file
	fileName = "CS 300 ABCU_Advising_Program_Input.csv";

	//Open File
	ifstream infile;
	infile.open(fileName);

	//Add file data into courses
	if (infile.is_open()) {
		string line;

		//Read through each line of file
		while (getline(infile, line)) {
			vector<string> tokens;
			string token;
			stringstream ss(line);

			//Tokenize at ','
			while (getline(ss, token, ',')) {
				tokens.push_back(token);
			}

			//Create course and add data from file
			Course newCourse = Course();
			newCourse.courseNumber = tokens[0];
			newCourse.courseName = tokens[1];

			//If preReqs exist, add to course
			if (tokens.size() > 2) {
				for (int i = 2; i < tokens.size(); i++) {
					newCourse.coursePreReqs.push_back(tokens[i]);
				}
			}
			//Add new course to courses
			courses.push_back(newCourse);

			// Add course prerequisite relationships to graph
			courseGraph[newCourse.courseNumber] =
				newCourse.coursePreReqs;
		}
		cout << "Data Structure Loaded Successfully." << endl;
	}
	else {
		cout << "Error: File Not Found." << endl;
	}
	infile.close();
}

// Traverse prerequisite graph using Depth-First Search
void DisplayPrerequisitePath(
	string courseNumber,
	unordered_set<string>& visited,
	int level) {

	// Stop if this course was already visited
	if (visited.find(courseNumber) != visited.end()) {
		return;
	}

	// Mark course as visited
	visited.insert(courseNumber);

	// Find this course in the graph
	auto course = courseGraph.find(courseNumber);

	// Stop if the course has no graph entry
	if (course == courseGraph.end()) {
		return;
	}

	// Visit each prerequisite
	for (const string& preReq : course->second) {

		// Skip empty prerequisite values
		if (preReq.empty()) {
			continue;
		}

		// Indent based on dependency level
		for (int i = 0; i < level; i++) {
			cout << "    ";
		}

		cout << "-> " << preReq << endl;

		// Recursively visit this prerequisite
		DisplayPrerequisitePath(
			preReq,
			visited,
			level + 1
		);
	}
}

// Display complete prerequisite dependency path
void PrintPrerequisitePath() {

	if (courses.empty()) {
		cout << "Error: Please Load File First." << endl;
		return;
	}

	string courseInput;

	cout << "Which course would you like "
		<< "a prerequisite path for?" << endl;

	cin >> courseInput;

	// Convert input to uppercase
	transform(
		courseInput.begin(),
		courseInput.end(),
		courseInput.begin(),
		::toupper
	);

	// Make sure course exists
	if (courseGraph.find(courseInput)
		== courseGraph.end()) {

		cout << "Invalid Course. Please Try Again."
			<< endl;

		return;
	}

	cout << endl;
	cout << "Prerequisite Dependency Path for "
		<< courseInput << ":" << endl;

	// Track courses visited by DFS
	unordered_set<string> visited;

	DisplayPrerequisitePath(
		courseInput,
		visited,
		1
	);

	cout << endl;
}

//Print Courses List
void PrintCourseList() {

	if (courses.size() > 0) {

		//Sort Courses Alphanumerically
		for (int i = 0; i < courses.size() - 1; i++) {
			for (int j = 0; j < courses.size() - i - 1; j++) {
				if (courses[j].courseNumber > courses[j + 1].courseNumber) {
					swap(courses[j + 1], courses[j]);
				}
			}
		}
		//Print Courses Names and Numbers
		cout << "Printing All Courses AlphaNumerically" << endl;
		cout << endl;

		for (int i = 0; i < courses.size(); ++i) {
			cout << courses[i].courseNumber << ",";
			cout << courses[i].courseName << endl;
		}
		cout << endl;
	}
	else {
		cout << "Error: Please Load File First." << endl;
	}
}
//Print Course Info
void PrintCoursesInfo() {


	if (courses.size() > 0) {
		string courseInput;
		bool courseFound = false;

		cout << "Which course would you like information on?" << endl;
		cin >> courseInput;

		transform(courseInput.begin(), courseInput.end(), courseInput.begin(), ::toupper);

		//Loop through courses to find match
		for (int i = 0; i < courses.size(); i++) {
			if (courses[i].courseNumber == courseInput) {
				courseFound = true;

				//Print Found Course
				cout << endl;
				cout << "Course Information" << endl;
				cout << endl;
				cout << courses[i].courseNumber << ",";
				cout << courses[i].courseName << endl;
				cout << "PreRequisites: ";
				if (courses[i].coursePreReqs.size() > 0) {
					int preReqSize = courses[i].coursePreReqs.size();

					//Loop Through PreReqs
					for (int j = 0; j < preReqSize - 1; j++) {
						cout << courses[i].coursePreReqs[j] << ", ";
					}
					cout << courses[i].coursePreReqs[preReqSize - 1];
					cout << endl;
				}
				else {
					cout << "None." << endl;

				}
			}
		}
		if (courseFound == false) {
			cout << "Invalid Course. Please Try Again." << endl;

		}
	}
	else {
		cout << "Error: Please Load File First." << endl;
	}
}

//Main Method

int main() {

	bool quit = false;

	//Program Heading
	cout << endl;
	cout << "Welcome to the Course Planner!" << endl;

	do {
		string input;

		//Print Menu
		cout << endl;
		cout << " 1. Load Data Structure" << endl;
		cout << " 2. Print Course List" << endl;
		cout << " 3. Print Course Info" << endl;
		cout << " 4. Print Prerequisite Path" << endl;
		cout << " 9. Exit" << endl;
		cout << endl;
		cout << "What would you like to do? ";
		cin >> input;
		cout << endl;

		//User Input Validation
		while ((input != "1") && (input != "2") && (input != "3") && (input != "4") && (input != "9")) {
			cout << input << " is not a valid option." << endl;

			cout << endl;
			cout << " 1. Load Data Structure" << endl;
			cout << " 2. Print Course List" << endl;
			cout << " 3. Print Course Info" << endl;
			cout << " 4. Print Prerequisite Path" << endl;
			cout << " 9. Exit" << endl;
			cout << endl;
			cout << "What would you like to do? ";
			cin >> input;
			cout << endl;	
		}
		//Method calls based on user choice
		if (input == "1") {
			LoadDataStructure();
		}
		if (input == "2") {
			PrintCourseList();
		}
		if (input == "3") {
			PrintCoursesInfo();
		}
		if (input == "4") {
			PrintPrerequisitePath();
		}
		if (input == "9") {
			cout << endl;
			cout << "Goodbye!" << endl;
			exit(quit);
		}
	} while (!quit);
	
	return 0;
}