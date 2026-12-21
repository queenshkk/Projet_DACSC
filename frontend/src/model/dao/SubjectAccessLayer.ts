import type { Subject } from '../entity/Subject'

export interface SubjectAccessLayer {
    load(): Promise<Array<Subject>>
    getList(): Array<Subject>
}