import fs from 'fs';

const content = fs.readFileSync('android/app/src/main/java/com/rafiq/quran/ui/mushaf/MushafScreen.kt', 'utf8');
const lines = content.split('\n');
const stack: { lineNum: number; line: string }[] = [];

for (let i = 0; i < lines.length; i++) {
  const line = lines[i];
  const stripped = line.replace(/\/\/.*$/, '').replace(/"(?:\\.|[^"\\])*"/g, '');
  for (const ch of stripped) {
    if (ch === '{') {
      stack.push({ lineNum: i + 1, line: line.trim() });
    }
    if (ch === '}') {
      if (stack.length === 0) {
        console.log(`Extra closing brace at line ${i + 1}`);
      } else {
        stack.pop();
      }
    }
  }
}

console.log('Stack at EOF (length ' + stack.length + '):');
for (const item of stack) {
  console.log(`Line ${item.lineNum}: ${item.line}`);
}
