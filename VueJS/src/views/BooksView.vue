<script setup lang="ts">

import { ref, onMounted } from 'vue'

import type { Book } from '../model/entity/Book'
import type { Author } from '../model/entity/Author'
import type { Subject } from '../model/entity/Subject'
import type { BookSearchVM } from '../model/viewmodel/BookSearchVM'

import type { BookAccessLayer } from '../model/dao/BookAccessLayer'
import type { AuthorAccessLayer } from '../model/dao/AuthorAccessLayer'
import type { SubjectAccessLayer } from '../model/dao/SubjectAccessLayer'
import type { CaddyAccessLayer } from '../model/dao/CaddyAccessLayer'

import { BookDAO_API } from '../model/dao/implementation/BookDAO_API'
import { AuthorDAO_API } from '../model/dao/implementation/AuthorDAO_API'
import { SubjectDAO_API } from '../model/dao/implementation/SubjectDAO_API'
import { CaddyDAO_API } from '../model/dao/implementation/CaddyDAO_API'

import { token } from '../model/AuthSession'

import BookSearch from '../components/BookSearch.vue'
import BooksTable from '../components/BooksTable.vue'

const books = ref<Array<Book>>([])
const authors = ref<Array<Author>>([])
const subjects = ref<Array<Subject>>([])

const message = ref('')

const bookDAO: BookAccessLayer = new BookDAO_API()
const authorDAO: AuthorAccessLayer = new AuthorDAO_API()
const subjectDAO: SubjectAccessLayer = new SubjectDAO_API()
const caddyDAO: CaddyAccessLayer = new CaddyDAO_API()

let criteresActuels: BookSearchVM = {}

onMounted(async () => {

    try {
        authors.value = await authorDAO.load()
        subjects.value = await subjectDAO.load()
        books.value = await bookDAO.load()
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
})

async function searchBooks(criteres: BookSearchVM) {

    try {
        criteresActuels = criteres

        books.value = await bookDAO.load(criteres)

        message.value = books.value.length + " livre(s) trouvé(s)"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

async function addBook(bookId: number, quantity: number) {

    try {
        await caddyDAO.addCaddy(token.value, bookId, quantity)

        books.value = await bookDAO.load(criteresActuels)

        message.value = "Livre ajouté au panier"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

</script>

<template>

    <h2>Catalogue des livres</h2>

    <BookSearch
        :authors="authors"
        :subjects="subjects"
        @search-books="searchBooks"
    />

    <p>{{ message }}</p>

    <BooksTable
        :books="books"
        :authors="authors"
        :subjects="subjects"
        :connected="token !== ''"
        @add-book="addBook"
    />

</template>