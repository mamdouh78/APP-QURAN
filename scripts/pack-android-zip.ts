import AdmZip from 'adm-zip';
import path from 'path';
import fs from 'fs';

const zip = new AdmZip();
const androidDir = path.resolve('android');
const outputZipPath = path.resolve('public/RafiqAlQuran-Complete-Project.zip');
const distZipPath = path.resolve('dist/RafiqAlQuran-Complete-Project.zip');

if (fs.existsSync(androidDir)) {
  zip.addLocalFolder(androidDir, 'RafiqAlQuran');
  fs.mkdirSync(path.dirname(outputZipPath), { recursive: true });
  zip.writeZip(outputZipPath);
  console.log('Successfully created public/RafiqAlQuran-Complete-Project.zip');

  if (fs.existsSync(path.dirname(distZipPath))) {
    fs.copyFileSync(outputZipPath, distZipPath);
    console.log('Successfully copied to dist/RafiqAlQuran-Complete-Project.zip');
  }
} else {
  console.error('Android directory not found!');
  process.exit(1);
}
