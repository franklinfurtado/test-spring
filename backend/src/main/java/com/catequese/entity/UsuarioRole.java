package com.catequese.entity;

import javax.persistence.*;

/**
 * Entidade que representa a associação M2M entre Usuario e Role.
 * 
 * @author Sistema Catequese
 */
@Entity
@Table(name = "usuario_roles")
public class UsuarioRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centro_id")
    private Centro centro;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    // Constructors
    public UsuarioRole() {}

    public UsuarioRole(Usuario usuario, Role role) {
        this.usuario = usuario;
        this.role = role;
    }

    public UsuarioRole(Usuario usuario, Role role, Centro centro) {
        this.usuario = usuario;
        this.role = role;
        this.centro = centro;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Centro getCentro() {
        return centro;
    }

    public void setCentro(Centro centro) {
        this.centro = centro;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return "UsuarioRole{" +
                "id=" + id +
                ", usuario=" + (usuario != null ? usuario.getEmail() : null) +
                ", role=" + (role != null ? role.getNome() : null) +
                ", centro=" + (centro != null ? centro.getNome() : null) +
                ", ativo=" + ativo +
                '}';
    }
}