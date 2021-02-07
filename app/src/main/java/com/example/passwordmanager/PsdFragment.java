package com.example.passwordmanager;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.Ohuang.ilivedata.LiveDataBus;
import com.Ohuang.ilivedata.MyLiveData;
import com.example.passwordmanager.databinding.FragmentPsdBinding;
import com.example.passwordmanager.db.AppDatabase;
import com.example.passwordmanager.db.UserBean;
import com.example.passwordmanager.db.UserBean2;
import com.example.util.base_util.ClipboardUtils;
import com.google.gson.Gson;
import com.qmuiteam.qmui.widget.dialog.QMUITipDialog;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class PsdFragment extends Fragment {
    private PsdActivity psdActivity;
    private FragmentPsdBinding fragmentPsdBinding;
    private View root;
    private ExecutorService executorService;
    private int id;

    private final String key="kirin9000";

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        psdActivity = (PsdActivity) context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_psd, container, false);
        fragmentPsdBinding = FragmentPsdBinding.bind(root);
        executorService = Executors.newSingleThreadExecutor();
        initView();
        if (!psdActivity.isAdd()) {
            initEvent();
        }
        return root;
    }

    private void initView() {
        fragmentPsdBinding.btnJson.setOnClickListener(v -> {
            CharSequence charSequence=ClipboardUtils.getText(getContext());
            if (charSequence==null){
                Toast.makeText(getContext(),"粘贴板没有内容",Toast.LENGTH_SHORT).show();
                return;
            }
            String json=charSequence.toString();
            Gson gson=new Gson();
            UserBean2 userBean2=null;
            try {
                userBean2 =gson.fromJson(json,UserBean2.class);
            }catch (Exception e){
                Toast.makeText(getContext(),"解析失败,剪贴板的内容不是本应用生成格式",Toast.LENGTH_LONG).show();
            }
            if (userBean2!=null) {
                String password="";
                try{
                byte[] psd = DESUtil.DESDecrypt(key,userBean2.getPassword());//对加密的密码进行解密
                password=new String(psd);
                }catch (Exception e){
                    Toast.makeText(getContext(),"解密失败",Toast.LENGTH_SHORT).show();
                }
                fragmentPsdBinding.etName.setText(userBean2.getName());
                fragmentPsdBinding.etUsername.setText(userBean2.getUsername());
                fragmentPsdBinding.etPassword.setText(password);
                fragmentPsdBinding.etContent.setText(userBean2.getContent());

                Toast.makeText(getContext(),"数据已成功导入",Toast.LENGTH_SHORT).show();
            }

        });

        fragmentPsdBinding.btnTojson.setOnClickListener(v -> {
          String name=fragmentPsdBinding.etName.getText().toString();
          String username=fragmentPsdBinding.etUsername.getText().toString();
          String psd=fragmentPsdBinding.etPassword.getText().toString();
          String content=fragmentPsdBinding.etContent.getText().toString();

           byte[] password=DESUtil.DESEncrypt(key,psd);//对密码进行加密
            UserBean2 userBean2=new UserBean2(name,username,password,content);
            Gson gson=new Gson();
            String json=gson.toJson(userBean2);
            ClipboardUtils.copyText(json,getContext());
            Toast.makeText(getContext(),"已复制到粘贴板了",Toast.LENGTH_SHORT).show();
        });

        fragmentPsdBinding.btnBack.setOnClickListener(v -> {
            getActivity().finish();
        });

        fragmentPsdBinding.btnSave.setOnClickListener(v -> {
            saveFun();
        });
    }

    private void initEvent() {
        MyLiveData.getInstance().with("UserBean", UserBean.class).observe(this, new Observer<UserBean>() {
            @Override
            public void onChanged(UserBean userBean) {
                id = userBean.getId();
                fragmentPsdBinding.etName.setText(userBean.getName());
                fragmentPsdBinding.etUsername.setText(userBean.getUsername());
                fragmentPsdBinding.etPassword.setText(userBean.getPassword());
                fragmentPsdBinding.etContent.setText(userBean.getContent());

            }
        });
    }

    private void saveFun() {
        UserBean userBean = new UserBean();
        userBean.setName(fragmentPsdBinding.etName.getText().toString());
        userBean.setUsername(fragmentPsdBinding.etUsername.getText().toString());
        userBean.setPassword(fragmentPsdBinding.etPassword.getText().toString());
        userBean.setContent(fragmentPsdBinding.etContent.getText().toString());
        if (psdActivity.isAdd()) {
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    AppDatabase.getInstance(getActivity().getApplicationContext()).getUserDao().insertUserBean(userBean);
                }
            });

        } else {
            userBean.setId(id);
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    AppDatabase.getInstance(getActivity().getApplicationContext()).getUserDao().updateUserBean(userBean);
                }
            });

        }

        LiveDataBus.get().with("showDialog", String.class).setValue("操作成功");
        getActivity().finish();
    }
}