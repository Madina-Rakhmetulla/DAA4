 Assignment 4 Report: Smart City Scheduling Analysis

Student: Rakhmetulla Madina
Group: SE-2430

Introduction

This project explores how algorithms from graph theory can be applied to smart city scheduling systems, such as traffic coordination, energy flow control, and task automation.
The goal was to understand how different algorithms — Tarjan’s SCC, Kahn’s Topological Sort, and DAG Shortest Paths — perform on graphs of various sizes and densities, and what kind of structural patterns affect their efficiency.
In simple terms, the experiment shows how a computer can plan and optimize a city’s daily tasks when everything depends on everything else.

Data Summary

Nine graphs were tested, grouped into small, medium, and large categories to simulate different scheduling scenarios — from local subsystems to city-scale dependency networks.

Category	Graph ID	Nodes	Edges	Density	SCC Count	Max SCC Size	Weight Model
Small	1	5	5	0.25	2	3	Vertex Weights
	2	6	6	0.20	2	3	Vertex Weights
	3	5	5	0.25	2	3	Vertex Weights
Medium	4	10	10	0.11	4	3	Vertex Weights
	5	10	10	0.11	3	4	Vertex Weights
	6	9	10	0.14	3	4	Vertex Weights
Large	7	20	25	0.07	6	5	Vertex Weights
	8	20	20	0.05	5	4	Vertex Weights
	9	20	24	0.06	5	6	Vertex Weights

Why vertex weights?
In real scheduling, each task (node) takes time to complete — not the dependency itself.
That’s why vertex weight model was chosen: it reflects processing duration more naturally than edge weights.

Results

Performance Summary

Graph Size	Avg. SCC Time (ms)	Avg. Topo Time (ms)	Avg. SP Time (ms)	Avg. Critical Path Time (ms)
Small (5–6 nodes)	0.13	0.08	0.05	0.06
Medium (9–10 nodes)	0.26	0.15	0.12	0.14
Large (20 nodes)	0.85	0.42	0.35	0.38

Execution time increases linearly with graph size. Even on large graphs, all algorithms stayed below 1 ms, showing excellent scalability.

Critical Path Insights

Graph ID	Longest Path	Path Components	Bottleneck Tasks
1	8	C0 → C1	B → D → E
2	9	C0 → C1	C → D → E → F
4	12	C0 → C1 → C2	B → D → E → F → G
7	18	C0 → C1 → C2 → C3	Multiple parallel chains

The critical path represents the longest time chain in a system — the sequence of tasks that cannot be delayed without affecting the entire process.
In smart-city terms, it’s like identifying which series of events (e.g., traffic light coordination + emergency route clearing) will take the most time if something slows down.

Analysis

1. Strongly Connected Components (Tarjan)
	•	Main observation: Tarjan’s algorithm handled cycles efficiently even on dense graphs.
	•	Bottlenecks: recursion depth and frequent stack operations.
	•	Insight: In city-like systems, cycles represent feedback loops — e.g., interdependent processes. Detecting and isolating them helps make the system manageable.

As graph density increased, DFS visits grew linearly, proving the algorithm’s O(V+E) behavior.

⸻

2. Topological Sorting (Kahn’s Algorithm)
	•	Performance: The most stable part of the pipeline; time barely changed across datasets.
	•	Why: Kahn’s queue mechanism fits perfectly for DAGs derived from SCC condensation.
	•	Observation: Sparse graphs run faster because they require fewer edge checks and indegree updates.

Well-compressed DAGs from SCC greatly simplify topological sorting — one of the key findings of this project.

⸻

3. DAG Shortest Path (and Critical Path)
	•	Bottleneck: Edge relaxation count, especially on large dense DAGs.
	•	Behavior: Linear growth with edge count; relaxation count ≈ edge count.
	•	Practical meaning:
	•	Shortest paths show the fastest possible completion sequence.
	•	Critical paths highlight maximum completion delay.

Using vertex weights reduced redundant edge checks and made execution faster in scheduling-style graphs.

Comparative Overview

Algorithm	Complexity	Scaling	Comments
Tarjan SCC	O(V + E)	Linear	Slightly higher recursion cost
Kahn Topo	O(V + E)	Linear	Consistently fastest
DAG Shortest Path	O(V + E)	Linear	Linear scaling, relaxation dominant

Execution time was far more sensitive to edge density than to the number of vertices — a key insight for optimizing large scheduling systems.

Discussion: Structure Effects
	•	Dense graphs: Many cross-dependencies increase SCC discovery time.
	•	Sparse graphs: Faster overall execution, easier topological sorting.
	•	Cycle-rich graphs: Tarjan dominates runtime; condensation helps simplify.
	•	Balanced graphs: Offer the best trade-off between accuracy and speed.

Graph structure directly affects algorithm behavior — confirming that design of the task dependency model itself can improve scheduling performance.

Conclusions
	1.	All three algorithms scale linearly, confirming theoretical expectations.
	2.	SCC detection is the most expensive phase on cyclic graphs, but essential for correctness.
	3.	Topological sorting remains the fastest and most predictable stage.
	4.	Critical path analysis provides practical insight for optimization and time management.
	5.	For Smart City scheduling, combining all three algorithms creates a robust, modular workflow.

Summary:
This project showed how theoretical graph algorithms can directly improve real scheduling problems.
When applied to Smart City contexts, they help the system “think ahead” — avoiding deadlocks, predicting delays, and ensuring smoother coordination across thousands of connected processes.

⸻

Хочешь, я теперь сделаю этот вариант красиво оформленным PDF-отчётом, как в Assignment 3 (с титульной страницей, таблицами и эмодзи/иконками сохраняемыми)?
