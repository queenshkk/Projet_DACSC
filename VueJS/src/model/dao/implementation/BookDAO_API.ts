import type { BookAccessLayer } from '../BookAccessLayer'
import type { Book } from '../../entity/Book'
import type { BookSearchVM } from '../../viewmodel/BookSearchVM.ts'

export class BookDAO_API implements BookAccessLayer {

    private selectedBooks: Array<Book>
    //private API_ENDPOINT: string = "http://localhost:8080/api/books"
    private API_ENDPOINT: string = "https://localhost:8443/api/books"

    constructor() {
        this.selectedBooks = []
    }

    public getList(): Array<Book> {
        return this.selectedBooks
    }

    public async load(criteres?: BookSearchVM): Promise<Array<Book>> {

        this.selectedBooks = []

        const params = new URLSearchParams()

        if (criteres) {

            if (typeof criteres.id === 'number') {
                params.append('id', criteres.id.toString())
            }

            if (criteres.title) {
                params.append('title', criteres.title)
            }

            if (criteres.authorLastName) {
                params.append('authorLastName', criteres.authorLastName)
            }

            if (criteres.authorFirstName) {
                params.append('authorFirstName', criteres.authorFirstName)
            }

            if (criteres.subjectName) {
                params.append('subjectName', criteres.subjectName)
            }

            if (typeof criteres.maxPrice === 'number') {
                params.append('maxPrice', criteres.maxPrice.toString())
            }
        }

        const res = await fetch(
            `${this.API_ENDPOINT}?${params.toString()}`
        )

        if (res.ok) {
            this.selectedBooks = await res.json()
        }
        else {
            throw new Error("Erreur lors de la recherche des livres")
        }

        return this.selectedBooks
    }

    public async getById(id: number): Promise<Book> {

        const res = await fetch(`${this.API_ENDPOINT}/${id}`)

        if (res.ok) {
            const book: Book = await res.json()
            return book
        }
        else {
            throw new Error("Livre introuvable")
        }
    }
}