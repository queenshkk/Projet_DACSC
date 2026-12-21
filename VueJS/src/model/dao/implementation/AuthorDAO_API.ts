import type { AuthorAccessLayer } from '../AuthorAccessLayer'
import type { Author } from '../../entity/Author'

export class AuthorDAO_API implements AuthorAccessLayer {

    private selectedAuthors: Array<Author>
    //private API_ENDPOINT: string = "http://localhost:8080/api/authors"
    private API_ENDPOINT: string = "https://localhost:8443/api/authors"

    constructor() {
        this.selectedAuthors = []
    }

    public getList(): Array<Author> {
        return this.selectedAuthors
    }

    public async load(): Promise<Array<Author>> {

        const res = await fetch(this.API_ENDPOINT)

        if (res.ok) {
            this.selectedAuthors = await res.json()
        }
        else {
            throw new Error("Erreur lors de la lecture des auteurs")
        }

        return this.selectedAuthors
    }
}