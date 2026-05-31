import { createStore } from "vuex";
const ADMIN_MEMBER = "admin_member";
export default createStore({
    state: {
      member: window.SessionStorage.get(ADMIN_MEMBER)||{},
        },
    mutations: {
        setMember(state, _member) {
          state.member = _member;
          window.SessionStorage.set(ADMIN_MEMBER, _member);
    }
    },
})