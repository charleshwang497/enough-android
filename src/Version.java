package io.github.charleshwang497.enough;

final class Version {
    static final String ROOT="https://github.com/charleshwang497/enough-android/releases";
    static boolean newer(String tag,String local){
        if(!tag.matches("v[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}")) throw new IllegalArgumentException();
        String[] a=tag.substring(1).split("\\."), b=local.split("\\.");
        for(int i=0;i<3;i++){
            int d=Integer.parseInt(a[i])-Integer.parseInt(b[i]);
            if(d!=0)return d>0;
        }
        return false;
    }
}
