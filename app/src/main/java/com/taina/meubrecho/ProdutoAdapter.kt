package com.taina.meubrecho

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

data class Produto(
    val id: Int,
    val nome: String,
    val descricao: String,
    val preco: Double
)

class ProdutoAdapter(
    private var produtos: List<Produto>,
    private val onEditar: (Produto) -> Unit,
    private val onExcluir: (Produto) -> Unit
) : RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder>() {

    class ProdutoViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nome: TextView = itemView.findViewById(R.id.tvNome)
        val descricao: TextView = itemView.findViewById(R.id.tvDescricao)
        val preco: TextView = itemView.findViewById(R.id.tvPreco)

        val btnEditar: Button = itemView.findViewById(R.id.btnEditarProduto)
        val btnExcluir: Button = itemView.findViewById(R.id.btnExcluirProduto)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProdutoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produto, parent, false)

        return ProdutoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProdutoViewHolder,
        position: Int
    ) {

        val produto = produtos[position]

        holder.nome.text = produto.nome
        holder.descricao.text = produto.descricao

        holder.preco.text = NumberFormat
            .getCurrencyInstance(Locale("pt", "BR"))
            .format(produto.preco)

        holder.btnEditar.setOnClickListener {
            onEditar(produto)
        }

        holder.btnExcluir.setOnClickListener {
            onExcluir(produto)
        }
    }

    override fun getItemCount(): Int {
        return produtos.size
    }

    fun atualizarLista(novaLista: List<Produto>) {
        produtos = novaLista
        notifyDataSetChanged()
    }
}
