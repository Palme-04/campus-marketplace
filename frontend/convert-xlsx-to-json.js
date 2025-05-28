/* eslint-env node */

const xlsx = require("xlsx");
const fs = require("fs");
const path = require("path");

// load file
const workbook = xlsx.readFile(path.join(__dirname, "src/assets/media/data/plz_austria.xlsx"));
const sheet = workbook.Sheets[workbook.SheetNames[0]];
const rawData = xlsx.utils.sheet_to_json(sheet);

// convert PLZ to string
const jsonData = rawData.map(entry => ({
  ...entry,
  PLZ: entry.PLZ.toString()
}));


// save as JSON
fs.writeFileSync(
  path.join(__dirname, "src/assets/media/data/plz_austria.json"),
  JSON.stringify(jsonData, null, 2)
);

console.log("✅ plz_austria.json creates successfully.");
