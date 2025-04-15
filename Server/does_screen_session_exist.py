#!/usr/bin/env python

"""
Check if a screen session exists.

If it does, give exit code 0.
If it doesn't, give exit code 1.
"""

import subprocess
import sys
from argparse import ArgumentParser
from typing import List

parser = ArgumentParser()
parser.add_argument("session_name")


def main(session_name: str) -> None:
    session_names = get_active_screen_sessions()
    if session_name in session_names:
        sys.exit(0)
    else:
        sys.exit(1)


def get_active_screen_sessions() -> List[str]:
    result = subprocess.run(["screen", "-ls"], stdout=subprocess.PIPE)
    output = result.stdout.decode("utf-8")
    if "No Sockets found" in output:
        return []
    assert "There is a screen on" in output

    # get lines
    lines = []
    for line in output.splitlines():
        if line.startswith("\t"):
            lines.append(line)

    # get session names
    session_names = []
    for line in lines:
        line = line.strip()
        line = line.split("\t")[0]
        line = line.split(".")[1]
        session_names.append(line)
    return session_names


if __name__ == "__main__":
    args = parser.parse_args()
    main(args.session_name)