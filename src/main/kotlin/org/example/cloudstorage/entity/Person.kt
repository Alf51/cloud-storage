package org.example.cloudstorage.entity

import jakarta.persistence.*
import org.hibernate.annotations.Cascade
import org.hibernate.annotations.CascadeType
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.io.Serializable

@Entity
@Table(name = "Persons")
class Person {

    @Column(name = "id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null;

    @Column(name = "login")
    var login: String? = null;

    @Column(name = "name")
    var name: String? = null;

    @Column(name = "password")
    var password: String? = null;

//    todo почему EAGER ? «жадная» загрузка, т.е. список ролей загружается вместе с пользователем сразу (не ждет пока к нему обратятся).
    @ElementCollection(targetClass = Role::class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "users_role", joinColumns = [JoinColumn(name = "id_client")])
//   todo тоже зачем ?
//    @Cascade(value = [CascadeType.PERSIST])
    var roles: Set<Role> = HashSet()
//
//    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
//        return this.roles.stream().map { role -> SimpleGrantedAuthority("ROLE_" + role.name) }.toList()
//    }

//    override fun getPassword(): String? {
//        return this.password
//    }
//
//    override fun getUsername(): String? {
//       return this.login
//    }
}