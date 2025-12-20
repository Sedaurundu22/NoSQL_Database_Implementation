#!/usr/bin/env python3
"""
Build validation script for NoSQL Database Implementation.
Enforces quality gates before code can be committed or deployed.
"""

import subprocess
import sys
from pathlib import Path


# Quality gate definitions
QUALITY_GATES = [
    (["mvn", "clean"], "Clean build artifacts"),
    (["mvn", "compile"], "Compile Java sources"),
    (["mvn", "package", "-DskipTests"], "Package JAR"),
]


def run_command(cmd: list[str], cwd: Path, description: str) -> bool:
    """Run a command and report success/failure."""
    print(f"\n{'='*60}")
    print(f"Running: {description}")
    print(f"Command: {' '.join(cmd)}")
    print(f"{'='*60}")
    
    result = subprocess.run(cmd, cwd=cwd, capture_output=False)
    
    if result.returncode == 0:
        print(f"✓ {description} PASSED")
        return True
    else:
        print(f"✗ {description} FAILED (exit code {result.returncode})")
        return False


def main():
    """Run all quality gates."""
    project_root = Path(__file__).parent.parent
    maven_project = project_root / "dbms-nosql"
    
    if not maven_project.exists():
        print(f"Error: Maven project not found at {maven_project}")
        sys.exit(1)
    
    print("NoSQL Database Implementation - Quality Gates")
    print(f"Project: {maven_project}")
    
    results = []
    for cmd, desc in QUALITY_GATES:
        passed = run_command(cmd, maven_project, desc)
        results.append((desc, passed))
    
    print(f"\n{'='*60}")
    print("QUALITY GATES SUMMARY")
    print(f"{'='*60}")
    
    for desc, passed in results:
        status = "✓ PASS" if passed else "✗ FAIL"
        print(f"{status}: {desc}")
    
    failed = [desc for desc, passed in results if not passed]
    
    if failed:
        print(f"\n✗ {len(failed)} gate(s) FAILED")
        sys.exit(1)
    else:
        print(f"\n✓ All {len(results)} gates PASSED")
        sys.exit(0)


if __name__ == "__main__":
    main()
