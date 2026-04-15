## CALC Mini Language Interpreter (Java)

This project implements a small interpreter for a custom scripting language called `CALC`.
It reads a `.calc` file, tokenizes it, parses it into an AST/instructions, and executes it.

### Language Summary

Examples:

```calc
x := 10
y := 20
result := x + y * 2

>> result
```

If:

```calc
? result > 30 =>
    >> "big number"
```

Loop:

```calc
@ 3 =>
    >> "hello"
```

### How to Run (Windows / PowerShell)

1. Open PowerShell and go to the project folder:

   ```powershell
   cd "C:\Users\hp\OneDrive\Desktop\assigment\calc-interpreter"
   ```

2. Compile all Java files using `javac`:

   ```powershell
   mkdir out -Force | Out-Null
   javac -encoding UTF-8 -d out $(Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
   ```

3. Run the interpreter with a `.calc` file path:

   ```powershell
   java -cp out interpreter.Main .\examples\sample1.calc
   ```

### Inputs and Output

The interpreter expects:
- `args[0]`: path to a `.calc` file

It prints results using `>>`.

### Included Example `.calc` Files

- `examples/sample1.calc`
- `examples/if_big_number.calc`
- `examples/loop_hello.calc`

