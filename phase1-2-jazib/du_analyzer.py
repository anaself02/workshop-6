# =============================================================================
# du_analyzer.py
# Phase 2: All-Definitions Audit — "Dead Data" Detection
# Workshop: The Agentic Guardrail — LKW Structural Testing
# Author: Jazib
# =============================================================================
# This script uses Python's AST (Abstract Syntax Tree) module to detect
# "Terminating Definitions" — variables that are redefined before their
# first value is ever consumed (a common anomaly in AI-generated code).
# =============================================================================

import ast

class DUAnalyzer(ast.NodeVisitor):
    def _init_(self):
        self.definitions = {}   # Tracks active definitions {var_name: line_number}
        self.violations = []    # Tracks All-Definitions violations

    def visit_Assign(self, node):
        """
        Called every time an assignment is found in the AST.
        If a variable is assigned again before being used, it's a violation.
        """
        for target in node.targets:
            if isinstance(target, ast.Name):
                var_name = target.id
                if var_name in self.definitions:
                    self.violations.append(
                        f"[ANOMALY] '{var_name}' redefined at line {node.lineno} "
                        f"before confirmed use. "
                        f"(Previous definition at line {self.definitions[var_name]})"
                    )
                self.definitions[var_name] = node.lineno
        self.generic_visit(node)

    def visit_Name(self, node):
        """
        Called every time a variable name is loaded (read/used).
        Removes the variable from active definitions — it has been consumed.
        """
        if isinstance(node.ctx, ast.Load) and node.id in self.definitions:
            del self.definitions[node.id]
        self.generic_visit(node)

    def report(self):
        """
        Prints the final audit report.
        """
        print("=" * 60)
        print("       DU-PAIR ANOMALY DETECTION REPORT")
        print("       Phase 2 — All-Definitions Audit")
        print("=" * 60)

        if self.violations:
            print(f"\n[!] {len(self.violations)} Violation(s) Found:\n")
            for v in self.violations:
                print(f"  -> {v}")
        else:
            print("\n[OK] No All-Definitions violations detected.")

        if self.definitions:
            print(f"\n[!] {len(self.definitions)} Dead Definition(s) — Defined but Never Used:\n")
            for var, line in self.definitions.items():
                print(f"  -> '{var}' defined at line {line} but never consumed.")
        else:
            print("\n[OK] No dead definitions detected.")

        print("\n" + "=" * 60)


# =============================================================================
# OPTION 1: Run on inline Python code string (for quick testing)
# =============================================================================

sample_code = """
def calculate_velocity(radar_dist, v2x_speed_limit, is_obstacle_detected):
    safety_buffer = 0.5
    target_velocity = 0.0

    if is_obstacle_detected:
        target_velocity = 0.0
    else:
        if radar_dist < v2x_speed_limit:
            target_velocity = radar_dist
        else:
            target_velocity = v2x_speed_limit

    return target_velocity
"""

print("\n--- Running on inline sample code ---")
analyzer = DUAnalyzer()
analyzer.visit(ast.parse(sample_code))
analyzer.report()


# =============================================================================
# OPTION 2: Run on an external Python file
# Uncomment the block below and set the correct filename to audit a .py file
# =============================================================================

# import os
#
# target_file = "AdaptiveCruiseController.py"  # Change to your target file
#
# if os.path.exists(target_file):
#     print(f"\n--- Running on file: {target_file} ---")
#     with open(target_file, "r") as source:
#         tree = ast.parse(source.read())
#     file_analyzer = DUAnalyzer()
#     file_analyzer.visit(tree)
#     file_analyzer.report()
# else:
#     print(f"[ERROR] File '{target_file}' not found. Make sure it's in the same directory.")