package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LangCppColor
import com.example.ui.theme.LangGoColor
import com.example.ui.theme.LangHtmlColor
import com.example.ui.theme.LangJavaColor
import com.example.ui.theme.LangJsColor
import com.example.ui.theme.LangPythonColor

enum class LanguageSpec(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val fileExtension: String,
    val accentColor: Color,
    val isOfflineWeb: Boolean,
    val isPrimaryCategory: Boolean,
    val wandboxDefaultCompiler: String,
    val wandboxCompilerPrefix: String,
    val wandboxOptions: String,
    val judge0LanguageId: Int,
    val pistonLanguage: String,
    val pistonVersion: String,
    val starterTemplate: String
) {
    PYTHON(
        id = "python",
        displayName = "Python",
        shortLabel = "PY",
        fileExtension = ".py",
        accentColor = LangPythonColor,
        isOfflineWeb = false,
        isPrimaryCategory = true,
        wandboxDefaultCompiler = "cpython-3.10.2",
        wandboxCompilerPrefix = "cpython-",
        wandboxOptions = "",
        judge0LanguageId = 71,
        pistonLanguage = "python",
        pistonVersion = "3.10.0",
        starterTemplate = """# Python 3 Starter in CodeRead IDE
def greet(name: str) -> str:
    return f"Hello, {name}! Welcome to CodeRead IDE."

if __name__ == "__main__":
    languages = ["Python", "Go", "HTML/CSS/JS", "C++", "Java", "JavaScript"]
    print(greet("Developer"))
    for idx, lang in enumerate(languages, start=1):
        print(f"  {idx}. {lang}")
"""
    ),
    GO(
        id = "go",
        displayName = "Go (Golang)",
        shortLabel = "GO",
        fileExtension = ".go",
        accentColor = LangGoColor,
        isOfflineWeb = false,
        isPrimaryCategory = true,
        wandboxDefaultCompiler = "go-1.21.4",
        wandboxCompilerPrefix = "go-",
        wandboxOptions = "",
        judge0LanguageId = 60,
        pistonLanguage = "go",
        pistonVersion = "1.16.2",
        starterTemplate = """package main

import (
    "fmt"
    "strings"
)

func main() {
    items := []string{"Fast", "Typed", "Concurrent"}
    fmt.Println("Hello, Go in CodeRead IDE!")
    fmt.Println("Strengths:", strings.Join(items, " • "))
}
"""
    ),
    HTML(
        id = "html",
        displayName = "HTML / CSS / JS",
        shortLabel = "WEB",
        fileExtension = ".html",
        accentColor = LangHtmlColor,
        isOfflineWeb = true,
        isPrimaryCategory = true,
        wandboxDefaultCompiler = "",
        wandboxCompilerPrefix = "",
        wandboxOptions = "",
        judge0LanguageId = 0,
        pistonLanguage = "",
        pistonVersion = "",
        starterTemplate = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <style>
    body {
      margin: 0;
      min-height: 100vh;
      display: grid;
      place-items: center;
      background: #0b0f17;
      color: #f1f5f9;
      font-family: system-ui, sans-serif;
    }
    .card {
      background: #131a26;
      border: 1px solid #2e3c56;
      border-radius: 18px;
      padding: 24px 28px;
      text-align: center;
      box-shadow: 0 12px 32px rgba(0,0,0,0.45);
    }
    h1 { color: #38bdf8; margin: 0 0 8px; font-size: 1.4rem; }
    p { color: #94a3b8; margin: 0 0 16px; }
    button {
      background: #38bdf8;
      color: #041e2b;
      border: none;
      padding: 10px 20px;
      border-radius: 10px;
      font-weight: 700;
      cursor: pointer;
    }
  </style>
</head>
<body>
  <div class="card">
    <h1>Offline Web Preview</h1>
    <p>HTML + CSS + JS running 100% locally.</p>
    <button onclick="bump()">Clicks: <span id="cnt">0</span></button>
  </div>
  <script>
    let n = 0;
    function bump() {
      n++;
      document.getElementById('cnt').textContent = n;
      console.log('Button clicked:', n);
    }
  </script>
</body>
</html>
"""
    ),
    CPP(
        id = "cpp",
        displayName = "C++",
        shortLabel = "C++",
        fileExtension = ".cpp",
        accentColor = LangCppColor,
        isOfflineWeb = false,
        isPrimaryCategory = false,
        wandboxDefaultCompiler = "gcc-13.2.0",
        wandboxCompilerPrefix = "gcc-",
        wandboxOptions = "warning,gnu++17",
        judge0LanguageId = 54,
        pistonLanguage = "cpp",
        pistonVersion = "10.2.0",
        starterTemplate = """#include <iostream>
#include <vector>
#include <algorithm>

int main() {
    std::vector<int> nums = {42, 7, 19, 3, 25};
    std::sort(nums.begin(), nums.end());
    std::cout << "Hello, C++17 in CodeRead IDE!\nSorted: ";
    for (int x : nums) {
        std::cout << x << " ";
    }
    std::cout << "\n";
    return 0;
}
"""
    ),
    JAVA(
        id = "java",
        displayName = "Java",
        shortLabel = "JAVA",
        fileExtension = ".java",
        accentColor = LangJavaColor,
        isOfflineWeb = false,
        isPrimaryCategory = false,
        wandboxDefaultCompiler = "openjdk-jdk-17+35",
        wandboxCompilerPrefix = "openjdk-",
        wandboxOptions = "",
        judge0LanguageId = 62,
        pistonLanguage = "java",
        pistonVersion = "15.0.2",
        starterTemplate = """import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<String> topics = List.of("OOP", "Streams", "Collections");
        System.out.println("Hello, Java in CodeRead IDE!");
        topics.forEach(t -> System.out.println(" - " + t));
    }
}
"""
    ),
    JAVASCRIPT(
        id = "javascript",
        displayName = "JavaScript",
        shortLabel = "JS",
        fileExtension = ".js",
        accentColor = LangJsColor,
        isOfflineWeb = false,
        isPrimaryCategory = false,
        wandboxDefaultCompiler = "nodejs-20.10.0",
        wandboxCompilerPrefix = "nodejs-",
        wandboxOptions = "",
        judge0LanguageId = 63,
        pistonLanguage = "javascript",
        pistonVersion = "18.15.0",
        starterTemplate = """// Modern JavaScript (Node.js)
const stack = ["JavaScript", "Python", "Go"];
const summary = stack.map((item, i) => `${'$'}{i + 1}. ${'$'}{item}`).join("\n");

console.log("Hello, JavaScript in CodeRead IDE!");
console.log(summary);
"""
    );

    companion object {
        fun fromId(id: String): LanguageSpec =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PYTHON
    }
}
