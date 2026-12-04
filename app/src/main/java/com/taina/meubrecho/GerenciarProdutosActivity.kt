package com.taina.meubrecho

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec


class GerenciarProdutosActivity : AppCompatActivity() {

    private lateinit var banco: BancoDadosHelper
    private lateinit var rvProdutos: RecyclerView
    private lateinit var tvListaVazia: TextView
    private lateinit var adapter: ProdutoAdapter

    private lateinit var etNome: EditText
    private lateinit var etDescricao: EditText
    private lateinit var etPreco: EditText
    private lateinit var btnSalvar: Button
    private lateinit var btnCancelar: Button

    private var produtoEmEdicao: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gerenciar_produtos)

        banco = BancoDadosHelper(this)

        etNome = findViewById(R.id.etNomeProduto)
        etDescricao = findViewById(R.id.etDescricaoProduto)
        etPreco = findViewById(R.id.etPrecoProduto)

        btnSalvar = findViewById(R.id.btnSalvarProduto)
        btnCancelar = findViewById(R.id.btnCancelarEdicao)

        rvProdutos = findViewById(R.id.rvProdutos)
        tvListaVazia = findViewById(R.id.tvListaVazia)

        rvProdutos.layoutManager = LinearLayoutManager(this)

        adapter = ProdutoAdapter(
            emptyList(),
            onEditar = { produto ->
                editarProduto(produto)
            },
            onExcluir = { produto ->
                confirmarExclusao(produto)
            }
        )

        rvProdutos.adapter = adapter

        carregarProdutos()

        btnSalvar.setOnClickListener {
            salvarProduto()
        }

        btnCancelar.setOnClickListener {
            limparFormulario()
        }
    }

    // CADASTRAR E ATUALIZAR PRODUTOS
    private fun salvarProduto() {

        val nome = etNome.text.toString().trim()
        val descricao = etDescricao.text.toString().trim()
        val precoTexto = etPreco.text.toString().trim()

        if (nome.isEmpty() ||
            descricao.isEmpty() ||
            precoTexto.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Preencha todos os campos!",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val preco = precoTexto.replace(",", ".").toDoubleOrNull()

        if (preco == null || preco <= 0) {

            Toast.makeText(
                this,
                "Digite um preço válido!",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val sucesso = if (produtoEmEdicao == null) {

            banco.inserirProduto(nome, descricao, preco)

        } else {

            banco.atualizarProduto(
                produtoEmEdicao!!,
                nome,
                descricao,
                preco
            )
        }

        if (sucesso) {

            val mensagem = if (produtoEmEdicao == null) {
                "Produto cadastrado com sucesso!"
            } else {
                "Produto atualizado com sucesso!"
            }

            Toast.makeText(
                this,
                mensagem,
                Toast.LENGTH_SHORT
            ).show()

            limparFormulario()
            carregarProdutos()

        } else {

            Toast.makeText(
                this,
                "Erro ao salvar produto!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // EDITAR PRODUTO
    private fun editarProduto(produto: Produto) {

        produtoEmEdicao = produto.id

        etNome.setText(produto.nome)
        etDescricao.setText(produto.descricao)
        etPreco.setText(produto.preco.toString())

        btnSalvar.text = "Salvar alterações"
        btnCancelar.visibility = View.VISIBLE

        Toast.makeText(
            this,
            "Edite os dados do produto!",
            Toast.LENGTH_SHORT
        ).show()
    }

    // EXCLUIR COM CONFIRMAÇÃO
    private fun confirmarExclusao(produto: Produto) {

        AlertDialog.Builder(this)
            .setTitle("Excluir produto")
            .setMessage("Deseja realmente excluir ${produto.nome}?")
            .setPositiveButton("Sim") { _, _ ->

                val sucesso = banco.excluirProduto(produto.id)

                if (sucesso) {

                    Toast.makeText(
                        this,
                        "Produto excluído!",
                        Toast.LENGTH_SHORT
                    ).show()

                    if (produtoEmEdicao == produto.id) {
                        limparFormulario()
                    }

                    carregarProdutos()

                } else {

                    Toast.makeText(
                        this,
                        "Erro ao excluir produto!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // LIMPAR FORMULÁRIO
    private fun limparFormulario() {

        etNome.text.clear()
        etDescricao.text.clear()
        etPreco.text.clear()

        produtoEmEdicao = null

        btnSalvar.text = "Cadastrar produto"
        btnCancelar.visibility = View.GONE
    }

    // ATUALIZAR LISTA
    private fun carregarProdutos() {

        val lista = banco.listarProdutos()

        adapter.atualizarLista(lista)

        if (lista.isEmpty()) {

            tvListaVazia.visibility = View.VISIBLE
            rvProdutos.visibility = View.GONE

        } else {

            tvListaVazia.visibility = View.GONE
            rvProdutos.visibility = View.VISIBLE
        }
    }
}


// ======================================
// BANCO DE DADOS SQLITE
// ======================================

class BancoDadosHelper(context: Context) :
    SQLiteOpenHelper(context, "MeuBrecho.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {

        criarTabelaProdutos(db)
        criarTabelaUsuarios(db)
    }

    // TABELA DE PRODUTOS
    private fun criarTabelaProdutos(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE produtos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                descricao TEXT NOT NULL,
                preco REAL NOT NULL
            )
        """)
    }

    // TABELA DE USUÁRIOS
    private fun criarTabelaUsuarios(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario TEXT NOT NULL COLLATE NOCASE UNIQUE,
                senha_salt TEXT NOT NULL,
                senha_hash TEXT NOT NULL,
                email TEXT,
                telefone TEXT,
                termos_aceitos INTEGER NOT NULL DEFAULT 0
            )
        """)
    }

    // ATUALIZAÇÃO DO BANCO
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        if (oldVersion < 2) {
            criarTabelaUsuarios(db)
        }
    }

    // ======================================
    // PROTEÇÃO DE SENHA
    // ======================================

    private fun gerarHashSenha(
        senha: String,
        salt: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec(
            senha.toCharArray(),
            salt,
            120000,
            256
        )

        return try {

            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded

        } finally {
            spec.clearPassword()
        }
    }

    // ======================================
    // CADASTRAR USUÁRIO
    // ======================================

    fun cadastrarUsuario(
        usuario: String,
        senha: String,
        email: String,
        telefone: String
    ): Boolean {

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val saltTexto = Base64.encodeToString(
            salt,
            Base64.NO_WRAP
        )

        val hashTexto = Base64.encodeToString(
            gerarHashSenha(senha, salt),
            Base64.NO_WRAP
        )

        val valores = ContentValues().apply {

            put("usuario", usuario)
            put("senha_salt", saltTexto)
            put("senha_hash", hashTexto)
            put("email", email)
            put("telefone", telefone)
            put("termos_aceitos", 1)
        }

        return try {

            writableDatabase.insertOrThrow(
                "usuarios",
                null,
                valores
            ) != -1L

        } catch (e: SQLiteConstraintException) {

            false
        }
    }

    // ======================================
    // VALIDAR LOGIN
    // ======================================

    fun validarLogin(
        usuario: String,
        senha: String
    ): Boolean {

        val cursor = readableDatabase.query(
            "usuarios",
            arrayOf("senha_salt", "senha_hash"),
            "usuario = ?",
            arrayOf(usuario),
            null,
            null,
            null,
            "1"
        )

        cursor.use {

            if (!it.moveToFirst()) {
                return false
            }

            val saltTexto = it.getString(0)
            val hashSalvo = it.getString(1)

            val salt = Base64.decode(
                saltTexto,
                Base64.NO_WRAP
            )

            val hashDigitado = gerarHashSenha(
                senha,
                salt
            )

            val hashOriginal = Base64.decode(
                hashSalvo,
                Base64.NO_WRAP
            )

            return MessageDigest.isEqual(
                hashDigitado,
                hashOriginal
            )
        }
    }

    // ======================================
    // CREATE: CADASTRAR PRODUTO
    // ======================================

    fun inserirProduto(
        nome: String,
        descricao: String,
        preco: Double
    ): Boolean {

        val valores = ContentValues().apply {

            put("nome", nome)
            put("descricao", descricao)
            put("preco", preco)
        }

        val resultado = writableDatabase.insert(
            "produtos",
            null,
            valores
        )

        return resultado != -1L
    }

    // ======================================
    // READ: LISTAR PRODUTOS
    // ======================================

    fun listarProdutos(): List<Produto> {

        val lista = mutableListOf<Produto>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM produtos ORDER BY id DESC",
            null
        )

        cursor.use {

            while (it.moveToNext()) {

                val produto = Produto(
                    id = it.getInt(
                        it.getColumnIndexOrThrow("id")
                    ),
                    nome = it.getString(
                        it.getColumnIndexOrThrow("nome")
                    ),
                    descricao = it.getString(
                        it.getColumnIndexOrThrow("descricao")
                    ),
                    preco = it.getDouble(
                        it.getColumnIndexOrThrow("preco")
                    )
                )

                lista.add(produto)
            }
        }

        return lista
    }

    // ======================================
    // UPDATE: ATUALIZAR PRODUTO
    // ======================================

    fun atualizarProduto(
        id: Int,
        nome: String,
        descricao: String,
        preco: Double
    ): Boolean {

        val valores = ContentValues().apply {

            put("nome", nome)
            put("descricao", descricao)
            put("preco", preco)
        }

        val resultado = writableDatabase.update(
            "produtos",
            valores,
            "id = ?",
            arrayOf(id.toString())
        )

        return resultado > 0
    }

    // ======================================
    // DELETE: EXCLUIR PRODUTO
    // ======================================

    fun excluirProduto(id: Int): Boolean {

        val resultado = writableDatabase.delete(
            "produtos",
            "id = ?",
            arrayOf(id.toString())
        )

        return resultado > 0
    }
}
