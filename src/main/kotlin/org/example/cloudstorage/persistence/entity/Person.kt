package org.example.cloudstorage.persistence.entity

import jakarta.persistence.*
import org.example.cloudstorage.storage.entity.StorageObject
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
    var roles: Set<Role> = HashSet()


    @OneToMany(mappedBy = "person", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    // mappedBy говорит, что главная связь описана в поле "person" класса StorageObject
    var storageObject: MutableSet<StorageObject> = HashSet()
}