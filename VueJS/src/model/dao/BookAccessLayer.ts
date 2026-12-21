import type { Book } from '../entity/Book'
import type { BookSearchVM } from '../viewmodel/BookSearchVM.ts'

export interface BookAccessLayer {
    load(criteres?: BookSearchVM): Promise<Array<Book>>
    getList(): Array<Book>
    getById(id: number): Promise<Book>
}