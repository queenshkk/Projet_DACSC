<script setup lang="ts">

import { ref } from 'vue'
import type { AuthAccessLayer } from '../model/dao/AuthAccessLayer'
import { AuthDAO_API } from '../model/dao/implementation/AuthDAO_API'
import { saveToken } from '../model/AuthSession'

const dao: AuthAccessLayer = new AuthDAO_API()

const lastName = ref('')
const firstName = ref('')
const clientNumber = ref<number>(0)
const message = ref('')

async function login() {
    try {
        const token = await dao.login(lastName.value, firstName.value, clientNumber.value)

        saveToken(token)

        message.value = "Connexion réussie !"
    }
    catch (error) {
        if (error instanceof Error) {
            message.value = error.message
        }
    }
}

</script>

<template>

    <h2>Connexion</h2>

    <form @submit.prevent="login">

        <div>
            <label>Nom : </label>
            <input v-model="lastName" required>
        </div>

        <div>
            <label>Prénom : </label>
            <input v-model="firstName" required>
        </div>

        <div>
            <label>Numéro de client : </label>
            <input type="number"
                   v-model.number="clientNumber"
                   min="1"
                   required>
        </div>

        <button type="submit">Se connecter</button>

    </form>

    <p>{{ message }}</p>

</template>