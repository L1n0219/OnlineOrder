import { readFileSync } from 'node:fs'
import { parse, compileScript, compileTemplate } from '@vue/compiler-sfc'

const file = process.argv[2]
const source = readFileSync(file, 'utf-8')
const { descriptor, errors } = parse(source, { filename: file })
if (errors.length) {
  console.error(`PARSE ERRORS [${file}]:`, errors)
  process.exit(1)
}
if (descriptor.scriptSetup || descriptor.script) {
  try {
    const r = compileScript(descriptor, { id: 'test' })
    if (r.errors?.length) {
      console.error(`SCRIPT ERRORS [${file}]:`, r.errors)
      process.exit(1)
    }
  } catch (e) {
    console.error(`SCRIPT EXCEPTION [${file}]:`, e.message)
    process.exit(1)
  }
}
if (descriptor.template) {
  const r = compileTemplate({ source: descriptor.template.content, filename: file, id: 'test' })
  if (r.errors.length) {
    console.error(`TEMPLATE ERRORS [${file}]:`, r.errors)
    process.exit(1)
  }
}
console.log(`OK [${file}] (script+template)`)
