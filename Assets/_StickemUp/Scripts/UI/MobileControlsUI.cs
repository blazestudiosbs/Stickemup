using StickemUp.Player;
using UnityEngine;

namespace StickemUp.UI
{
    public class MobileControlsUI : MonoBehaviour
    {
        [SerializeField] private PlayerController2D playerController;
        [SerializeField] private PlayerShooter playerShooter;

        public void BindPlayerController(PlayerController2D controller)
        {
            playerController = controller;
        }

        public void BindPlayerShooter(PlayerShooter shooter)
        {
            playerShooter = shooter;
        }

        public void MoveLeftDown()
        {
            if (playerController != null)
            {
                playerController.SetMoveInput(-1f);
            }
        }

        public void MoveRightDown()
        {
            if (playerController != null)
            {
                playerController.SetMoveInput(1f);
            }
        }

        public void MoveReleased()
        {
            if (playerController != null)
            {
                playerController.ClearMoveInput();
            }
        }

        public void FirePressed()
        {
            if (playerShooter != null)
            {
                playerShooter.FireRequested();
            }
        }
    }
}
