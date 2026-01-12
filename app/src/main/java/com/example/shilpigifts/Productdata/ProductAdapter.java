package com.example.shilpigifts.Productdata;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.shilpigifts.ProductDetails;
import com.example.shilpigifts.R;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;

    public ProductAdapter(Context context, List<Product> list) {
        this.context = context;
        this.productList = list;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = productList.get(position);
        holder.txtPrice.setText(p.price);
        holder.txtStock.setText(p.stock);
        Glide.with(context)
                .load(p.image_url)
                .placeholder(R.drawable.splash_logo)
                .error(R.drawable.splash_logo)
                .diskCacheStrategy(DiskCacheStrategy.ALL) // cache original + resized image
                .into(holder.imgProduct);

        if (p.stock.endsWith("out of Stock")){
            holder.viewProduct.setEnabled(false);
            holder.txtStock.setTextColor(context.getResources().getColor(R.color.red));
          
        }
        holder.go_product_details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ProductDetails.class);
                intent.putExtra("id", p.id);
                intent.putExtra("name", p.name);
                intent.putExtra("model", p.model);
                intent.putExtra("price", p.price);
                intent.putExtra("stock", p.stock);
                intent.putExtra("category_name", p.category_name);
                intent.putExtra("image_url", p.image_url);
                context.startActivity(intent);
            }
        });

        holder.viewProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ProductDetails.class);
                intent.putExtra("id", p.id);
                intent.putExtra("name", p.name);
                intent.putExtra("model", p.model);
                intent.putExtra("price", p.price);
                intent.putExtra("stock", p.stock);
                intent.putExtra("category_name", p.category_name);
                intent.putExtra("image_url", p.image_url);
                context.startActivity(intent);



            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtPrice, txtStock;

        AppCompatButton viewProduct;

        private CardView go_product_details;


        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtStock = itemView.findViewById(R.id.txtStock);
            viewProduct = itemView.findViewById(R.id.viewProduct);
            go_product_details = itemView.findViewById(R.id.go_product_details);
        }
    }
}
