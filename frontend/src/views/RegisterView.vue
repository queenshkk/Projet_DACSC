<script setup lang="ts">

import { ref } from 'vue'
import type { AuthAccessLayer } from '../model/dao/AuthAccessLayer'
import { AuthDAO_API } from '../model/dao/implementation/AuthDAO_API'

const dao: AuthAccessLayer = new AuthDAO_API()

const lastName = ref('')
const firstName = ref('')
const message = ref('')

async function register() {
    try {
        const client = await dao.register(lastName.value, firstName.value)

        message.value = "Inscription réussie ! Numéro client : " + client.id
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

</script>

<template>

    <h2>Inscription</h2>

    <form @submit.prevent="register">

        <div>
            <label>Nom : </label>
            <input v-model="lastName" required>
        </div>

        <div>
            <label>Prénom : </label>
            <input v-model="firstName" required>
        </div>

        <button type="submit">S'inscrire</button>

    </form>

    <p>{{ message }}</p>

</template>