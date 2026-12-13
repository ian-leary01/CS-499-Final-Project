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

using namespace std;

//Initialize  objects and variables
struct Course {
	string courseNumber;
	string courseName;
	vector <string> coursePreReqs;
};

vector<Course> courses;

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
		}
		cout << "Data Structure Loaded Successfully." << endl;
	}
	else {
		cout << "Error: File Not Found." << endl;
	}
	infile.close();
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
		cout << " 9. Exit" << endl;
		cout << endl;
		cout << "What would you like to do? ";
		cin >> input;
		cout << endl;

		//User Input Validation
		while ((input != "1") && (input != "2") && (input != "3") && (input != "9")) {
			cout << input << " is not a valid option." << endl;

			cout << endl;
			cout << " 1. Load Data Structure" << endl;
			cout << " 2. Print Course List" << endl;
			cout << " 3. Print Course Info" << endl;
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
		if (input == "9") {
			cout << endl;
			cout << "Goodbye!" << endl;
			exit(quit);
		}
	} while (!quit);
	
	return 0;
}