import type { SubjectAccessLayer } from '../SubjectAccessLayer'
import type { Subject } from '../../entity/Subject'

export class SubjectDAO_API implements SubjectAccessLayer {

    private selectedSubjects: Array<Subject>
    //private API_ENDPOINT: string = "http://localhost:8080/api/subjects"
    private API_ENDPOINT: string = "https://localhost:8443/api/subjects"


    constructor() {
        this.selectedSubjects = []
    }

    public getList(): Array<Subject> {
        return this.selectedSubjects
    }

    public async load(): Promise<Array<Subject>> {

        const res = await fetch(this.API_ENDPOINT)

        if (res.ok) {
            this.selectedSubjects = await res.json()
        }
        else {
            throw new Error("Erreur lors de la lecture des sujets")
        }

        return this.selectedSubjects
    }
}