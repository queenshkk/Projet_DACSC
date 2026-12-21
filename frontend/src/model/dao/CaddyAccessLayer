import type { CaddyItem } from '../entity/CaddyItem'

export interface CaddyAccessLayer {

    load(token: string): Promise<Array<CaddyItem>>

    getList(): Array<CaddyItem>

    addCaddy(token: string, bookId: number, quantity: number): Promise<void>

    updateQuantity(token: string, bookId: number, quantity: number): Promise<void>

    deleteCaddy(token: string, bookId: number): Promise<void>

    cleanCaddy(token: string): Promise<void>

    payCaddy(token: string): Promise<void>
}