import {defineStore} from 'pinia'

export const useRoadStore = defineStore('road', {
    state: () => ({
        roadId: 'road1'
    }),
    actions: {
        setRoadId(id){
            this.roadId = id
        }
    }
})