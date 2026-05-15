#include<iostream>
#include<stdint.h>
using namespace std;

long const mod = 1000001011;
long const inv3 = 666667341;

long long qpow(long long a, long long b, long long mod) {
    long long res = 1;
    a %= mod;

    while (b > 0) {
        if (b & 1) {
            res = (__int128)res * a % mod;
        }

        a = (__int128)a * a % mod;
        b >>= 1;
    }

    return res;
}

int main(){
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    cout.tie(nullptr);

    long long n = 0;
    cin >> n;
    long long x = 0;
    long long ans = 0;
    // 14 * 2^n
    x += 14 * qpow(2, n, mod) % mod;
    // 9n
    x -= 9 * n % mod;
    if(n & 1){ //odd
        x -= 10;
    }else{
        x -= 11;
    }
    x = (x % mod + mod) % mod;
    ans = x * inv3 % mod;
    cout << ans << endl;
    return 0;
}