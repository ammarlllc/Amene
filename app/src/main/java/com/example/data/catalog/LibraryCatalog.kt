package com.example.data.catalog

import com.example.model.LanguageSpec
import com.example.model.PdfBook

object LibraryCatalog {
    val bundledBooks: List<PdfBook> = listOf(
        PdfBook(
            id = "py_fundamentals",
            title = "Python 3 Fundamentals",
            subtitle = "Variables, Control Flow & Data Structures",
            language = LanguageSpec.PYTHON,
            assetPath = "pdfs/python_fundamentals.pdf",
            pageCountEstimate = 4,
            level = "Beginner",
            topics = listOf("Variables", "Loops", "Dicts", "Functions"),
            tryCodeSample = """# Python 3 Practice: Comprehensions & Fibonacci
def fibonacci(n: int) -> list[int]:
    seq = [0, 1]
    while len(seq) < n:
        seq.append(seq[-1] + seq[-2])
    return seq[:n]

nums = [1, 2, 3, 4, 5, 6]
evens = [n * 10 for n in nums if n % 2 == 0]
print("Fibonacci(8):", fibonacci(8))
print("Evens x10:", evens)
"""
        ),
        PdfBook(
            id = "py_algorithms",
            title = "Python Algorithms & Drills",
            subtitle = "Memoization, Binary Search & Hash Maps",
            language = LanguageSpec.PYTHON,
            assetPath = "pdfs/python_algorithms.pdf",
            pageCountEstimate = 3,
            level = "Intermediate",
            topics = listOf("Recursion", "Binary Search", "Two Sum"),
            tryCodeSample = """# Binary Search & Two Sum Practice
def binary_search(arr, target):
    lo, hi = 0, len(arr) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1

data = [4, 9, 15, 23, 42]
print("Index of 23:", binary_search(data, 23))
"""
        ),
        PdfBook(
            id = "go_essentials",
            title = "Go (Golang) Essentials",
            subtitle = "Slices, Structs, Goroutines & Channels",
            language = LanguageSpec.GO,
            assetPath = "pdfs/go_essentials.pdf",
            pageCountEstimate = 4,
            level = "Beginner",
            topics = listOf("Slices", "Structs", "Goroutines", "Channels"),
            tryCodeSample = """package main

import "fmt"

func main() {
    ch := make(chan string, 2)
    go func() { ch <- "goroutine 1 ready" }()
    go func() { ch <- "goroutine 2 ready" }()

    fmt.Println(<-ch)
    fmt.Println(<-ch)
}
"""
        ),
        PdfBook(
            id = "go_cli_patterns",
            title = "Go CLI & Error Patterns",
            subtitle = "Stdin Scanning, Defer & Error Values",
            language = LanguageSpec.GO,
            assetPath = "pdfs/go_cli_patterns.pdf",
            pageCountEstimate = 3,
            level = "Intermediate",
            topics = listOf("Errors", "Defer", "bufio.Scanner"),
            tryCodeSample = """package main

import (
    "errors"
    "fmt"
)

func divide(a, b float64) (float64, error) {
    if b == 0 {
        return 0, errors.New("division by zero")
    }
    return a / b, nil
}

func main() {
    defer fmt.Println("Cleanup finished!")
    res, err := divide(22, 7)
    if err != nil {
        fmt.Println("Error:", err)
        return
    }
    fmt.Printf("Result: %.4f\n", res)
}
"""
        ),
        PdfBook(
            id = "html_css_mastery",
            title = "Modern HTML5 & CSS3 Mastery",
            subtitle = "Semantic Markup, Flexbox, Grid & Variables",
            language = LanguageSpec.HTML,
            assetPath = "pdfs/html_css_mastery.pdf",
            pageCountEstimate = 3,
            level = "Beginner",
            topics = listOf("HTML5", "Flexbox", "CSS Grid", "Variables"),
            tryCodeSample = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <style>
    :root { --bg: #0f172a; --card: #1e293b; --accent: #38bdf8; }
    body { margin: 0; padding: 20px; background: var(--bg); color: #f8fafc; font-family: sans-serif; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; }
    .tile { background: var(--card); border: 1px solid #334155; border-radius: 14px; padding: 16px; }
    .tile h3 { color: var(--accent); margin: 0 0 6px; }
  </style>
</head>
<body>
  <h2>CSS Grid Showcase</h2>
  <div class="grid">
    <div class="tile"><h3>Flex</h3><p>1D alignment</p></div>
    <div class="tile"><h3>Grid</h3><p>2D layout</p></div>
    <div class="tile"><h3>Vars</h3><p>Clean theming</p></div>
  </div>
</body>
</html>
"""
        ),
        PdfBook(
            id = "html_forms_canvas",
            title = "Interactive HTML & JS DOM",
            subtitle = "Events, Forms & HTML5 Canvas Drawing",
            language = LanguageSpec.HTML,
            assetPath = "pdfs/html_forms_canvas.pdf",
            pageCountEstimate = 3,
            level = "Intermediate",
            topics = listOf("DOM Events", "Forms", "Canvas 2D"),
            tryCodeSample = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <style>
    body { background: #0b0f17; color: #f1f5f9; font-family: system-ui; padding: 24px; text-align: center; }
    canvas { border: 1px solid #2e3c56; border-radius: 12px; background: #131a26; margin-top: 12px; }
    button { background: #34d399; color: #03261a; border: none; padding: 8px 16px; border-radius: 8px; font-weight: 700; }
  </style>
</head>
<body>
  <h3>HTML5 Canvas Painter</h3>
  <button onclick="draw()">Draw Random Block</button><br/>
  <canvas id="c" width="260" height="150"></canvas>
  <script>
    const ctx = document.getElementById("c").getContext("2d");
    function draw() {
      ctx.fillStyle = `hsl(${'$'}{Math.random() * 360}, 85%, 60%)`;
      ctx.fillRect(Math.random() * 200, Math.random() * 90, 48, 48);
    }
    draw();
  </script>
</body>
</html>
"""
        ),
        PdfBook(
            id = "cpp_stl_guide",
            title = "Modern C++17 & STL Reference",
            subtitle = "Vectors, Hash Maps, Lambdas & Algorithms",
            language = LanguageSpec.CPP,
            assetPath = "pdfs/cpp_stl_guide.pdf",
            pageCountEstimate = 3,
            level = "Intermediate",
            topics = listOf("STL Vector", "unordered_map", "Lambdas"),
            tryCodeSample = """#include <iostream>
#include <vector>
#include <algorithm>
#include <unordered_map>

int main() {
    std::vector<int> nums = {5, 1, 4, 2, 3};
    std::sort(nums.begin(), nums.end());
    auto square = [](int x) { return x * x; };
    for (int x : nums) {
        std::cout << x << "^2 = " << square(x) << "\n";
    }
    return 0;
}
"""
        ),
        PdfBook(
            id = "java_oop_collections",
            title = "Java OOP & Collections Guide",
            subtitle = "Classes, Streams API, List & HashMap",
            language = LanguageSpec.JAVA,
            assetPath = "pdfs/java_oop_collections.pdf",
            pageCountEstimate = 3,
            level = "Intermediate",
            topics = listOf("Streams", "Collections", "Interfaces"),
            tryCodeSample = """import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6);
        int sumEvens = nums.stream()
            .filter(n -> n % 2 == 0)
            .mapToInt(Integer::intValue)
            .sum();
        System.out.println("Sum of evens: " + sumEvens);
    }
}
"""
        ),
        PdfBook(
            id = "js_es6_guide",
            title = "Modern JavaScript (ES6+) Handbook",
            subtitle = "Destructuring, Array Ops & Async/Await",
            language = LanguageSpec.JAVASCRIPT,
            assetPath = "pdfs/javascript_es6_guide.pdf",
            pageCountEstimate = 3,
            level = "Beginner",
            topics = listOf("ES6", "Map/Reduce", "Async/Await"),
            tryCodeSample = """const prices = [12, 25, 8, 40];
const totalOver10 = prices
  .filter(p => p > 10)
  .reduce((acc, p) => acc + p, 0);

console.log("Filtered sum (>10):", totalOver10);

async function runDemo() {
  const status = await Promise.resolve({ ready: true, lang: "ES6+" });
  console.log("Async result:", JSON.stringify(status));
}
runDemo();
"""
        )
    )

    fun findById(id: String): PdfBook? = bundledBooks.firstOrNull { it.id == id }
}
