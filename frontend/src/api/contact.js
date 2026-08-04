import request from '../utils/request'

export function createContact(data) {
    return request.post('/contacts', data)
}

export function getMySentContacts() {
    return request.get('/contacts/my-contacts')
}

export function getMyReceivedContacts() {
    return request.get('/contacts/received')
}

export function reviewContact(id, status, rejectReason) {
    return request.put(`/contacts/${id}/review`, { status, rejectReason })
}

export function deleteContact(id) {
    return request.delete(`/contacts/${id}`)
}