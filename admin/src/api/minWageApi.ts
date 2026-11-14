import { commit, db, delay, respond } from './mockDb'

export const minWageApi = {
  /** 최근 연도가 위로 */
  async list() {
    await delay()
    const list = [...db.minWages].sort((a, b) => b.year - a.year)
    return respond(list)
  },

  /** 있는 연도면 고치고, 없는 연도면 추가한다 */
  async save(year: number, hourlyWage: number) {
    await delay()
    if (!Number.isInteger(year) || year < 2000 || year > 2100) throw new Error('연도를 확인하세요')
    if (!Number.isInteger(hourlyWage) || hourlyWage <= 0) throw new Error('시급을 확인하세요')

    const found = db.minWages.find((w) => w.year === year)
    if (found) found.hourlyWage = hourlyWage
    else db.minWages.push({ year, hourlyWage })
    commit()
  },
}
