using System;
using UnityEngine;

namespace StickemUp.Core
{
    public class Health2D : MonoBehaviour
    {
        [SerializeField] private int maxHealth = 3;
        [SerializeField] private int currentHealth = 3;

        public event Action<Health2D> HealthChanged;
        public event Action<Health2D> Died;

        public int MaxHealth => maxHealth;
        public int CurrentHealth => currentHealth;
        public bool IsAlive => currentHealth > 0;

        private void Awake()
        {
            maxHealth = Mathf.Max(1, maxHealth);
            currentHealth = Mathf.Clamp(currentHealth, 0, maxHealth);
        }

        public void SetHealth(int value)
        {
            currentHealth = Mathf.Clamp(value, 0, maxHealth);
            HealthChanged?.Invoke(this);

            if (currentHealth <= 0)
            {
                Died?.Invoke(this);
            }
        }

        public void Damage(int amount)
        {
            if (amount <= 0 || !IsAlive)
            {
                return;
            }

            SetHealth(currentHealth - amount);
        }

        public void Heal(int amount)
        {
            if (amount <= 0 || !IsAlive)
            {
                return;
            }

            SetHealth(currentHealth + amount);
        }

        public void ResetHealth()
        {
            SetHealth(maxHealth);
        }
    }
}
