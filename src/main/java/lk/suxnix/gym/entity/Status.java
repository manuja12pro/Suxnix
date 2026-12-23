package lk.suxnix.gym.entity;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "status")
@NamedQuery(name = "status.findByStatus",
        query = "FROM Status s WHERE s.value =:value")
public class Status implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 45, unique = true)
    private String value;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public enum Type {
        ACTIVE,
        PENDING,
        INACTIVE,
        BLOCKED,
        DELIVERED,
        PACKING,
        CANCELED,
        VERIFIED,
        COMPLETED,
        INDEX,
        APPROVED
    }

}
